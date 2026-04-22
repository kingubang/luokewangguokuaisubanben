from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func
from typing import Optional
from datetime import datetime
from app.database import get_db
from app.models.chat_message import ChatMessage, MessageType
from app.models.user import User
from app.schemas.chat_message import ChatMessageCreate, ChatMessageResponse, ChatMessageListResponse
from app.routers.user import get_current_user

router = APIRouter(prefix="/api/v1/chat", tags=["世界频道"])


async def get_message_by_id(db: AsyncSession, message_id: int) -> Optional[ChatMessage]:
    """获取消息"""
    result = await db.execute(select(ChatMessage).where(ChatMessage.id == message_id))
    return result.scalar_one_or_none()


@router.get("/channel/{channel}", response_model=ChatMessageListResponse)
async def get_channel_messages(
    channel: str = Query("world", description="频道名称"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(50, ge=1, le=200, description="每页数量"),
    db: AsyncSession = Depends(get_db)
):
    """获取频道消息"""
    query = select(ChatMessage).where(
        ChatMessage.channel == channel,
        ChatMessage.is_reviewed == 1
    ).order_by(ChatMessage.created_at.desc())
    
    # 统计总数
    count_result = await db.execute(
        select(func.count(ChatMessage.id)).where(
            ChatMessage.channel == channel,
            ChatMessage.is_reviewed == 1
        )
    )
    total = count_result.scalar()
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    messages = result.scalars().all()
    
    # 检查是否有更多消息
    has_more = total > page * page_size
    
    return ChatMessageListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[ChatMessageResponse.model_validate(m) for m in messages],
        has_more=has_more
    )


@router.get("/latest", response_model=ChatMessageListResponse)
async def get_latest_messages(
    channel: str = Query("world", description="频道名称"),
    since_id: Optional[int] = Query(None, description="从指定消息ID之后获取"),
    limit: int = Query(50, ge=1, le=200, description="获取数量"),
    db: AsyncSession = Depends(get_db)
):
    """获取最新消息（用于轮询/长轮询）"""
    query = select(ChatMessage).where(
        ChatMessage.channel == channel,
        ChatMessage.is_reviewed == 1
    )
    
    if since_id:
        query = query.where(ChatMessage.id > since_id)
    
    query = query.order_by(ChatMessage.created_at.asc()).limit(limit)
    result = await db.execute(query)
    messages = result.scalars().all()
    
    return ChatMessageListResponse(
        total=len(messages),
        page=1,
        page_size=limit,
        items=[ChatMessageResponse.model_validate(m) for m in messages],
        has_more=len(messages) >= limit
    )


@router.get("/{message_id}", response_model=ChatMessageResponse)
async def get_message(message_id: int, db: AsyncSession = Depends(get_db)):
    """获取消息详情"""
    message = await get_message_by_id(db, message_id)
    if not message:
        raise HTTPException(status_code=404, detail="消息不存在")
    return ChatMessageResponse.model_validate(message)


@router.post("/", response_model=ChatMessageResponse, status_code=201)
async def send_message(
    message_data: ChatMessageCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """发送消息"""
    # 检查用户是否被禁言
    if current_user.is_muted:
        if current_user.mute_expire_time and current_user.mute_expire_time < datetime.now():
            current_user.is_muted = False
            await db.commit()
        else:
            raise HTTPException(status_code=403, detail="您已被禁言")
    
    # 内容过滤（简化版）
    forbidden_words = ["test", "spam"]
    for word in forbidden_words:
        if word in message_data.content.lower():
            raise HTTPException(status_code=400, detail="消息内容包含敏感词")
    
    message = ChatMessage(
        **message_data.model_dump(),
        user_id=current_user.id,
        is_reviewed=1  # 默认审核通过
    )
    db.add(message)
    await db.commit()
    await db.refresh(message)
    
    return ChatMessageResponse.model_validate(message)


@router.delete("/{message_id}", status_code=204)
async def delete_message(
    message_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """删除消息"""
    message = await get_message_by_id(db, message_id)
    if not message:
        raise HTTPException(status_code=404, detail="消息不存在")
    
    if message.user_id != current_user.id and current_user.level not in ["admin", "moderator"]:
        raise HTTPException(status_code=403, detail="无权删除此消息")
    
    await db.delete(message)
    await db.commit()


@router.post("/{message_id}/like")
async def like_message(
    message_id: int,
    db: AsyncSession = Depends(get_db)
):
    """点赞消息"""
    message = await get_message_by_id(db, message_id)
    if not message:
        raise HTTPException(status_code=404, detail="消息不存在")
    
    message.like_count += 1
    await db.commit()
    
    return {"message": "点赞成功", "like_count": message.like_count}


@router.get("/message/{message_id}/quoted")
async def get_quoted_message(
    message_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取引用的消息"""
    message = await get_message_by_id(db, message_id)
    if not message:
        raise HTTPException(status_code=404, detail="消息不存在")
    
    if message.quoted_message_id:
        quoted = await get_message_by_id(db, message.quoted_message_id)
        if quoted:
            return ChatMessageResponse.model_validate(quoted)
    
    return None
