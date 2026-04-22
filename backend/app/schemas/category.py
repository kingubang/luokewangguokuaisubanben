from pydantic import BaseModel, Field
from typing import Optional, List


class CategoryBase(BaseModel):
    """分类基础schema"""
    name: str = Field(..., min_length=1, max_length=50, description="分类名称")
    description: Optional[str] = Field(None, description="分类描述")
    icon: Optional[str] = Field(None, description="图标")
    color: Optional[str] = Field(None, description="颜色")
    sort_order: int = Field(0, description="排序权重")
    require_level: int = Field(0, description="所需用户等级")
    require_vip: bool = Field(False, description="是否需要VIP")
    parent_id: Optional[int] = Field(None, description="父分类ID")


class CategoryCreate(CategoryBase):
    """创建分类"""
    is_active: bool = Field(True, description="是否启用")
    is_show: bool = Field(True, description="是否显示")


class CategoryUpdate(BaseModel):
    """更新分类"""
    name: Optional[str] = Field(None, min_length=1, max_length=50, description="分类名称")
    description: Optional[str] = Field(None, description="分类描述")
    icon: Optional[str] = Field(None, description="图标")
    color: Optional[str] = Field(None, description="颜色")
    sort_order: Optional[int] = Field(None, description="排序权重")
    require_level: Optional[int] = Field(None, description="所需用户等级")
    require_vip: Optional[bool] = Field(None, description="是否需要VIP")
    parent_id: Optional[int] = Field(None, description="父分类ID")
    is_active: Optional[bool] = Field(None, description="是否启用")
    is_show: Optional[bool] = Field(None, description="是否显示")


class CategoryResponse(CategoryBase):
    """分类响应"""
    id: int
    is_active: bool = True
    is_show: bool = True
    post_count: int = 0
    children: List["CategoryResponse"] = Field(default_factory=list)

    class Config:
        from_attributes = True


# 前向引用
CategoryResponse.model_rebuild()
