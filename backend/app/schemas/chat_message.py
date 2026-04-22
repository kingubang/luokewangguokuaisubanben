from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime
from app.schemas.user import UserBrief


class ChatMessageBase(BaseModel):
    """聊天消息基础schema"""
    content: str = Field(..., description="消息内容")
    message_type: str = Field("text", description="消息类型")
    channel: str = Field("world", description="频道")
    extra_data: Optional[dict] = Field(None, description="扩展数据")


class ChatMessageCreate(ChatMessageBase):
    """创建聊天消息"""
    quoted_message_id: Optional[int] = Field(None, description="引用消息ID")


class ChatMessageResponse(ChatMessageBase):
    """聊天消息响应"""
    id: int
    user_id: int
    sender: Optional[UserBrief] = None
    quoted_message_id: Optional[int] = None
    quoted_message: Optional["ChatMessageResponse"] = None
    is_reviewed: int = 1
    like_count: int = 0
    created_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class ChatMessageListResponse(BaseModel):
    """聊天消息列表响应"""
    total: int
    page: int
    page_size: int
    items: List[ChatMessageResponse]
    has_more: bool = False


# 前向引用
ChatMessageResponse.model_rebuild()
