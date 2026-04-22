from sqlalchemy import Column, Integer, String, Text, DateTime, Boolean, JSON, ForeignKey
from sqlalchemy.sql import func
from app.database import Base


class Comment(Base):
    """评论表"""
    __tablename__ = "forum_comments"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="评论ID")
    post_id = Column(Integer, ForeignKey("forum_posts.id"), nullable=False, index=True, comment="帖子ID")
    user_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="用户ID")
    parent_id = Column(Integer, nullable=True, comment="父评论ID（用于回复）")

    content = Column(Text, nullable=False, comment="评论内容")
    images = Column(JSON, default=list, comment="图片列表")

    # 统计数据
    likes = Column(Integer, default=0, comment="点赞数")
    reply_count = Column(Integer, default=0, comment="回复数")

    # 状态
    is_hidden = Column(Boolean, default=False, comment="是否隐藏")
    is_deleted = Column(Boolean, default=False, comment="是否删除")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def __repr__(self):
        return f"<Comment {self.id}>"
