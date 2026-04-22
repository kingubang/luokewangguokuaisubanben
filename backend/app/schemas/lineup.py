from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime
from app.schemas.user import UserBrief


class LineupBase(BaseModel):
    """阵容基础schema"""
    name: str = Field(..., min_length=1, max_length=100, description="阵容名称")
    description: Optional[str] = Field(None, description="阵容描述")
    pets: List[dict] = Field(default_factory=list, description="宠物ID列表和位置")
    synergy_effect: Optional[str] = Field(None, description="组合效果说明")
    tags: List[str] = Field(default_factory=list, description="标签列表")


class LineupCreate(LineupBase):
    """创建阵容"""
    is_public: bool = Field(True, description="是否公开")


class LineupUpdate(BaseModel):
    """更新阵容"""
    name: Optional[str] = Field(None, min_length=1, max_length=100, description="阵容名称")
    description: Optional[str] = Field(None, description="阵容描述")
    pets: Optional[List[dict]] = Field(None, description="宠物ID列表和位置")
    synergy_effect: Optional[str] = Field(None, description="组合效果说明")
    tags: Optional[List[str]] = Field(None, description="标签列表")
    is_public: Optional[bool] = Field(None, description="是否公开")


class LineupResponse(LineupBase):
    """阵容响应"""
    id: int
    user_id: int
    author: Optional[UserBrief] = None
    likes: int = 0
    views: int = 0
    favorites: int = 0
    usage_count: int = 0
    is_public: bool = True
    is_featured: bool = False
    related_pet_ids: List[int] = Field(default_factory=list)
    created_at: Optional[datetime] = None
    updated_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class LineupListResponse(BaseModel):
    """阵容列表响应"""
    total: int
    page: int
    page_size: int
    items: List[LineupResponse]
