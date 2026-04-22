from sqlalchemy import Column, Integer, String, Text, DateTime, Boolean, JSON, ForeignKey
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
from app.database import Base
import enum


class PostType(str, enum.Enum):
    """帖子类型"""
    GUIDE = "guide"            # 攻略
    DISCUSSION = "discussion"  # 讨论
    QUESTION = "question"      # 问答
    NEWS = "news"              # 资讯
    SHOWOFF = "showoff"        # 秀宠


class PostStatus(str, enum.Enum):
    """帖子状态"""
    PENDING = "pending"      # 待审核
    APPROVED = "approved"    # 已通过
    REJECTED = "rejected"    # 已拒绝
    DRAFT = "draft"          # 草稿
    HIDDEN = "hidden"        # 已隐藏
    DELETED = "deleted"      # 已删除


class Post(Base):
    """论坛帖子表"""
    __tablename__ = "forum_posts"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="帖子ID")
    title = Column(String(200), nullable=False, index=True, comment="标题")
    content = Column(Text, nullable=False, comment="内容")

    # 分类
    category_id = Column(Integer, nullable=False, default=0, index=True, comment="版块分类ID")
    post_type = Column(String(20), nullable=False, comment="帖子类型")
    tags = Column(JSON, default=list, comment="标签列表")

    # 作者
    user_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="作者ID")

    # 图片
    images = Column(JSON, default=list, comment="图片URL列表")

    # 关联宠物
    related_pets = Column(JSON, default=list, comment="关联的宠物ID列表")

    # 统计数据
    views = Column(Integer, default=0, comment="浏览数")
    likes = Column(Integer, default=0, comment="点赞数")
    collects = Column(Integer, default=0, comment="收藏数")
    comment_count = Column(Integer, default=0, comment="评论数")

    # 状态
    status = Column(String(20), default="pending", comment="帖子状态")
    is_pinned = Column(Boolean, default=False, comment="是否置顶")
    is_essence = Column(Boolean, default=False, comment="是否精华")

    # 权限
    visibility = Column(String(20), default="public", comment="可见性")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")
    published_at = Column(DateTime, nullable=True, comment="发布时间")

    def __repr__(self):
        return f"<Post {self.id}: {self.title}>"
