from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime
from app.schemas.user import UserBrief


class PostBase(BaseModel):
    """帖子基础schema"""
    title: str = Field(..., min_length=1, max_length=200, description="标题")
    content: str = Field(..., min_length=1, description="内容")
    category_id: int = Field(0, description="版块分类ID")
    post_type: str = Field("discussion", description="帖子类型")
    tags: List[str] = Field(default_factory=list, description="标签列表")
    images: List[str] = Field(default_factory=list, description="图片URL列表")
    related_pets: List[int] = Field(default_factory=list, description="关联的宠物ID列表")
    visibility: str = Field("public", description="可见性")


class PostCreate(PostBase):
    """创建帖子"""
    pass


class PostUpdate(BaseModel):
    """更新帖子"""
    title: Optional[str] = Field(None, min_length=1, max_length=200, description="标题")
    content: Optional[str] = Field(None, min_length=1, description="内容")
    category_id: Optional[int] = Field(None, description="版块分类ID")
    post_type: Optional[str] = Field(None, description="帖子类型")
    tags: Optional[List[str]] = Field(None, description="标签列表")
    images: Optional[List[str]] = Field(None, description="图片URL列表")
    related_pets: Optional[List[int]] = Field(None, description="关联的宠物ID列表")
    visibility: Optional[str] = Field(None, description="可见性")


class PostResponse(PostBase):
    """帖子响应"""
    id: int
    user_id: int
    author: Optional[UserBrief] = None
    views: int = 0
    likes: int = 0
    collects: int = 0
    comment_count: int = 0
    status: str = "pending"
    is_pinned: bool = False
    is_essence: bool = False
    created_at: Optional[datetime] = None
    updated_at: Optional[datetime] = None
    published_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class PostListResponse(BaseModel):
    """帖子列表响应"""
    total: int
    page: int
    page_size: int
    items: List[PostResponse]
