from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime
from app.schemas.user import UserBrief


class CommentBase(BaseModel):
    """评论基础schema"""
    content: str = Field(..., min_length=1, description="评论内容")
    images: List[str] = Field(default_factory=list, description="图片列表")


class CommentCreate(CommentBase):
    """创建评论"""
    post_id: int = Field(..., description="帖子ID")
    parent_id: Optional[int] = Field(None, description="父评论ID")


class CommentUpdate(BaseModel):
    """更新评论"""
    content: Optional[str] = Field(None, min_length=1, description="评论内容")
    images: Optional[List[str]] = Field(None, description="图片列表")


class CommentResponse(CommentBase):
    """评论响应"""
    id: int
    post_id: int
    user_id: int
    parent_id: Optional[int] = None
    author: Optional[UserBrief] = None
    likes: int = 0
    reply_count: int = 0
    is_hidden: bool = False
    is_deleted: bool = False
    created_at: Optional[datetime] = None
    updated_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class CommentListResponse(BaseModel):
    """评论列表响应"""
    total: int
    page: int
    page_size: int
    items: List[CommentResponse]
