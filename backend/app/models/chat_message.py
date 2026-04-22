from sqlalchemy import Column, Integer, String, Text, DateTime, Enum, ForeignKey
from sqlalchemy.sql import func
from app.database import Base
import enum


class MessageType(str, enum.Enum):
    """消息类型"""
    TEXT = "text"                  # 文本消息
    IMAGE = "image"               # 图片
    PET_SHARE = "pet_share"       # 宠物分享
    LINEUP_SHARE = "lineup_share" # 阵容分享
    SYSTEM = "system"             # 系统消息


class ChatMessage(Base):
    """世界频道消息表"""
    __tablename__ = "chat_messages"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="消息ID")
    user_id = Column(Integer, ForeignKey("user_info.id"), nullable=False, index=True, comment="用户ID")

    # 消息内容
    message_type = Column(Enum(MessageType), default=MessageType.TEXT, comment="消息类型")
    content = Column(Text, nullable=False, comment="消息内容")

    # 附加数据
    extra_data = Column(Text, nullable=True, comment="扩展数据 JSON")

    # 频道
    channel = Column(String(50), default="world", comment="频道 world/guild/friend")

    # 引用回复
    quoted_message_id = Column(Integer, nullable=True, comment="引用消息ID")

    # 敏感词检测
    is_reviewed = Column(Integer, default=1, comment="是否审核通过 0-待审 1-通过 2-拒绝")

    # 统计
    like_count = Column(Integer, default=0, comment="点赞数")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="发送时间")

    def __repr__(self):
        return f"<ChatMessage {self.id}: {self.content[:20]}>"
