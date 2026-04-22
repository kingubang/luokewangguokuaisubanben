from sqlalchemy import Column, Integer, String, Text, DateTime, JSON, ForeignKey
from sqlalchemy.sql import func
from app.database import Base


class Lineup(Base):
    """阵容推荐表"""
    __tablename__ = "lineup_recommendations"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="阵容ID")
    name = Column(String(100), nullable=False, comment="阵容名称")
    description = Column(Text, nullable=True, comment="阵容描述")

    # 作者
    user_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="作者ID")

    # 阵容宠物（最多6个）
    pets = Column(JSON, default=list, comment="宠物ID列表和位置")
    # 格式: [{"pet_id": 1, "position": 1}, {"pet_id": 2, "position": 2}, ...]

    # 宠物组合效果
    synergy_effect = Column(Text, nullable=True, comment="组合效果说明")

    # 标签
    tags = Column(JSON, default=list, comment="标签列表")

    # 统计
    likes = Column(Integer, default=0, comment="点赞数")
    views = Column(Integer, default=0, comment="浏览数")
    favorites = Column(Integer, default=0, comment="收藏数")
    usage_count = Column(Integer, default=0, comment="使用次数")

    # 状态
    is_public = Column(Integer, default=1, comment="是否公开 0-否 1-是")
    is_featured = Column(Integer, default=0, comment="是否精选")

    # 关联宠物
    related_pet_ids = Column(JSON, default=list, comment="涉及的宠物ID")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def __repr__(self):
        return f"<Lineup {self.id}: {self.name}>"
