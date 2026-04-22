from sqlalchemy import Column, Integer, DateTime, ForeignKey, UniqueConstraint
from sqlalchemy.sql import func
from app.database import Base


class UserFollow(Base):
    """用户关注表"""
    __tablename__ = "user_follows"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="ID")
    follower_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="关注者ID")
    following_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="被关注者ID")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="关注时间")

    # 唯一约束：同一用户不能重复关注同一个用户
    __table_args__ = (
        UniqueConstraint('follower_id', 'following_id', name='uix_follower_following'),
    )

    def __repr__(self):
        return f"<UserFollow {self.follower_id} -> {self.following_id}>"
