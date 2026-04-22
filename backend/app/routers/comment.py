from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func
from typing import Optional
from app.database import get_db
from app.models.comment import Comment
from app.models.post import Post
from app.models.user import User
from app.schemas.comment import CommentCreate, CommentUpdate, CommentResponse, CommentListResponse
from app.routers.user import get_current_user

router = APIRouter(prefix="/api/v1/comments", tags=["评论"])


async def get_comment_by_id(db: AsyncSession, comment_id: int) -> Optional[Comment]:
    """获取评论"""
    result = await db.execute(select(Comment).where(Comment.id == comment_id))
    return result.scalar_one_or_none()


@router.get("/post/{post_id}", response_model=CommentListResponse)
async def get_post_comments(
    post_id: int,
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    db: AsyncSession = Depends(get_db)
):
    """获取帖子的评论"""
    query = select(Comment).where(
        Comment.post_id == post_id,
        Comment.is_deleted == False
    ).order_by(Comment.created_at.desc())
    
    # 统计总数
    count_result = await db.execute(
        select(func.count(Comment.id)).where(
            Comment.post_id == post_id,
            Comment.is_deleted == False
        )
    )
    total = count_result.scalar()
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    comments = result.scalars().all()
    
    return CommentListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[CommentResponse.model_validate(c) for c in comments]
    )


@router.get("/{comment_id}", response_model=CommentResponse)
async def get_comment(comment_id: int, db: AsyncSession = Depends(get_db)):
    """获取评论详情"""
    comment = await get_comment_by_id(db, comment_id)
    if not comment or comment.is_deleted:
        raise HTTPException(status_code=404, detail="评论不存在")
    return CommentResponse.model_validate(comment)


@router.post("/", response_model=CommentResponse, status_code=201)
async def create_comment(
    comment_data: CommentCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建评论"""
    # 检查帖子是否存在
    post_result = await db.execute(select(Post).where(Post.id == comment_data.post_id))
    post = post_result.scalar_one_or_none()
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    # 如果是回复，检查父评论是否存在
    if comment_data.parent_id:
        parent = await get_comment_by_id(db, comment_data.parent_id)
        if not parent or parent.is_deleted:
            raise HTTPException(status_code=404, detail="父评论不存在")
    
    comment = Comment(
        **comment_data.model_dump(),
        user_id=current_user.id
    )
    db.add(comment)
    
    # 更新帖子评论数
    post.comment_count += 1
    
    # 如果是回复，更新父评论回复数
    if comment_data.parent_id:
        parent_result = await db.execute(
            select(Comment).where(Comment.id == comment_data.parent_id)
        )
        parent = parent_result.scalar_one_or_none()
        if parent:
            parent.reply_count += 1
    
    # 更新用户评论数
    current_user.comment_count += 1
    
    await db.commit()
    await db.refresh(comment)
    return CommentResponse.model_validate(comment)


@router.put("/{comment_id}", response_model=CommentResponse)
async def update_comment(
    comment_id: int,
    comment_data: CommentUpdate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新评论"""
    comment = await get_comment_by_id(db, comment_id)
    if not comment or comment.is_deleted:
        raise HTTPException(status_code=404, detail="评论不存在")
    
    if comment.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权修改此评论")
    
    update_data = comment_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(comment, key, value)
    
    await db.commit()
    await db.refresh(comment)
    return CommentResponse.model_validate(comment)


@router.delete("/{comment_id}", status_code=204)
async def delete_comment(
    comment_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """删除评论"""
    comment = await get_comment_by_id(db, comment_id)
    if not comment:
        raise HTTPException(status_code=404, detail="评论不存在")
    
    if comment.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权删除此评论")
    
    comment.is_deleted = True
    await db.commit()


@router.post("/{comment_id}/like")
async def like_comment(
    comment_id: int,
    db: AsyncSession = Depends(get_db)
):
    """点赞评论"""
    comment = await get_comment_by_id(db, comment_id)
    if not comment or comment.is_deleted:
        raise HTTPException(status_code=404, detail="评论不存在")
    
    comment.likes += 1
    await db.commit()
    
    return {"message": "点赞成功", "likes": comment.likes}


@router.get("/{comment_id}/replies", response_model=CommentListResponse)
async def get_comment_replies(
    comment_id: int,
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: AsyncSession = Depends(get_db)
):
    """获取评论的回复"""
    query = select(Comment).where(
        Comment.parent_id == comment_id,
        Comment.is_deleted == False
    ).order_by(Comment.created_at.asc())
    
    count_result = await db.execute(
        select(func.count(Comment.id)).where(
            Comment.parent_id == comment_id,
            Comment.is_deleted == False
        )
    )
    total = count_result.scalar()
    
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    comments = result.scalars().all()
    
    return CommentListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[CommentResponse.model_validate(c) for c in comments]
    )
