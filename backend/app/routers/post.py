from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func, update
from typing import Optional
from app.database import get_db
from app.models.post import Post
from app.models.user import User
from app.schemas.post import PostCreate, PostUpdate, PostResponse, PostListResponse
from app.schemas.user import UserBrief
from app.routers.user import get_current_user

router = APIRouter(prefix="/api/v1/posts", tags=["帖子"])


async def get_post_by_id(db: AsyncSession, post_id: int) -> Optional[Post]:
    """获取帖子"""
    result = await db.execute(select(Post).where(Post.id == post_id))
    return result.scalar_one_or_none()


@router.get("/", response_model=PostListResponse)
async def list_posts(
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    category_id: Optional[int] = Query(None, description="分类ID"),
    post_type: Optional[str] = Query(None, description="帖子类型"),
    keyword: Optional[str] = Query(None, description="搜索关键词"),
    user_id: Optional[int] = Query(None, description="用户ID"),
    db: AsyncSession = Depends(get_db)
):
    """获取帖子列表"""
    query = select(Post).where(Post.status == "approved")
    
    if category_id:
        query = query.where(Post.category_id == category_id)
    if post_type:
        query = query.where(Post.post_type == post_type)
    if keyword:
        query = query.where(Post.title.contains(keyword) | Post.content.contains(keyword))
    if user_id:
        query = query.where(Post.user_id == user_id)
    
    # 排序：置顶优先，然后按时间
    query = query.order_by(Post.is_pinned.desc(), Post.created_at.desc())
    
    # 统计总数
    count_query = select(func.count(Post.id)).where(Post.status == "approved")
    if category_id:
        count_query = count_query.where(Post.category_id == category_id)
    count_result = await db.execute(count_query)
    total = count_result.scalar()
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    posts = result.scalars().all()
    
    return PostListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[PostResponse.model_validate(p) for p in posts]
    )


@router.get("/{post_id}", response_model=PostResponse)
async def get_post(post_id: int, db: AsyncSession = Depends(get_db)):
    """获取帖子详情"""
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    # 增加浏览数
    post.views += 1
    await db.commit()
    
    return PostResponse.model_validate(post)


@router.post("/", response_model=PostResponse, status_code=201)
async def create_post(
    post_data: PostCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建帖子"""
    post = Post(
        **post_data.model_dump(),
        user_id=current_user.id,
        status="pending"  # 默认待审核
    )
    db.add(post)
    
    # 更新用户发帖数
    current_user.post_count += 1
    
    await db.commit()
    await db.refresh(post)
    return PostResponse.model_validate(post)


@router.put("/{post_id}", response_model=PostResponse)
async def update_post(
    post_id: int,
    post_data: PostUpdate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新帖子"""
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    if post.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权修改此帖子")
    
    update_data = post_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(post, key, value)
    
    await db.commit()
    await db.refresh(post)
    return PostResponse.model_validate(post)


@router.delete("/{post_id}", status_code=204)
async def delete_post(
    post_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """删除帖子"""
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    if post.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权删除此帖子")
    
    post.status = "deleted"
    await db.commit()


@router.post("/{post_id}/like")
async def like_post(
    post_id: int,
    db: AsyncSession = Depends(get_db)
):
    """点赞帖子"""
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    post.likes += 1
    await db.commit()
    
    return {"message": "点赞成功", "likes": post.likes}


@router.post("/{post_id}/collect")
async def collect_post(
    post_id: int,
    db: AsyncSession = Depends(get_db)
):
    """收藏帖子"""
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    post.collects += 1
    await db.commit()
    
    return {"message": "收藏成功", "collects": post.collects}


@router.post("/{post_id}/pin")
async def pin_post(
    post_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """置顶帖子"""
    if current_user.level not in ["admin", "moderator"]:
        raise HTTPException(status_code=403, detail="无权操作")
    
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    post.is_pinned = not post.is_pinned
    await db.commit()
    
    return {"message": "操作成功", "is_pinned": post.is_pinned}


@router.post("/{post_id}/essence")
async def mark_essence(
    post_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """标记精华"""
    if current_user.level not in ["admin", "moderator"]:
        raise HTTPException(status_code=403, detail="无权操作")
    
    post = await get_post_by_id(db, post_id)
    if not post:
        raise HTTPException(status_code=404, detail="帖子不存在")
    
    post.is_essence = not post.is_essence
    await db.commit()
    
    return {"message": "操作成功", "is_essence": post.is_essence}
