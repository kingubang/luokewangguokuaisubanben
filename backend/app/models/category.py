from sqlalchemy import Column, Integer, String, Text, DateTime, Boolean, ForeignKey
from sqlalchemy.sql import func
from app.database import Base


class Category(Base):
    """论坛版块分类表"""
    __tablename__ = "forum_categories"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="分类ID")
    name = Column(String(50), nullable=False, comment="分类名称")
    description = Column(Text, nullable=True, comment="分类描述")
    icon = Column(String(50), nullable=True, comment="图标")
    color = Column(String(20), nullable=True, comment="颜色")

    # 排序
    sort_order = Column(Integer, default=0, comment="排序权重")

    # 状态
    is_active = Column(Boolean, default=True, comment="是否启用")
    is_show = Column(Boolean, default=True, comment="是否显示")

    # 统计
    post_count = Column(Integer, default=0, comment="帖子数")

    # 权限
    require_level = Column(Integer, default=0, comment="所需用户等级")
    require_vip = Column(Boolean, default=False, comment="是否需要VIP")

    # 父分类（支持二级分类）
    parent_id = Column(Integer, nullable=True, comment="父分类ID")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def __repr__(self):
        return f"<Category {self.id}: {self.name}>"
