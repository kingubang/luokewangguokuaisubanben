from sqlalchemy import Column, Integer, String, DateTime, Boolean, Enum, JSON, Text
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
from app.database import Base
import enum


class UserLevel(str, enum.Enum):
    """用户等级"""
    NEWBIE = "newbie"        # 新手
    MEMBER = "member"        # 正式会员
    VIP = "vip"              # VIP
    MODERATOR = "moderator"  # 版主
    ADMIN = "admin"          # 管理员


class User(Base):
    """用户信息表"""
    __tablename__ = "user_info"

    id = Column(Integer, primary_key=True, autoincrement=True, comment="用户ID")
    username = Column(String(50), unique=True, nullable=False, index=True, comment="用户名")
    email = Column(String(100), unique=True, nullable=True, index=True, comment="邮箱")
    phone = Column(String(20), nullable=True, comment="手机号")
    password_hash = Column(String(255), nullable=False, comment="密码哈希")

    # 用户资料
    nickname = Column(String(50), nullable=True, comment="昵称")
    avatar_url = Column(String(255), nullable=True, comment="头像URL")
    bio = Column(Text, nullable=True, comment="个人简介")

    # 社交信息
    level = Column(Enum(UserLevel), default=UserLevel.NEWBIE, comment="用户等级")
    experience = Column(Integer, default=0, comment="经验值")
    coin = Column(Integer, default=0, comment="金币")

    # 宠物收藏
    favorite_pets = Column(JSON, default=list, comment="收藏的宠物ID列表")
    owned_pets = Column(JSON, default=list, comment="拥有的宠物ID列表")

    # 统计
    post_count = Column(Integer, default=0, comment="发帖数")
    comment_count = Column(Integer, default=0, comment="评论数")
    like_count = Column(Integer, default=0, comment="获赞数")

    # VIP相关
    vip_expire_time = Column(DateTime, nullable=True, comment="VIP到期时间")

    # 封禁状态
    is_active = Column(Boolean, default=True, comment="是否激活")
    is_banned = Column(Boolean, default=False, comment="是否被封禁")
    is_muted = Column(Boolean, default=False, comment="是否被禁言")
    mute_expire_time = Column(DateTime, nullable=True, comment="禁言到期时间")
    is_verified = Column(Boolean, default=False, comment="是否认证")
    last_login_at = Column(DateTime, nullable=True, comment="最后登录时间")

    # 第三方登录
    wechat_openid = Column(String(100), unique=True, nullable=True, index=True, comment="微信OpenID")
    wechat_unionid = Column(String(100), unique=True, nullable=True, index=True, comment="微信UnionID")
    qq_openid = Column(String(100), unique=True, nullable=True, index=True, comment="QQ OpenID")

    # 扩展数据
    settings = Column(JSON, default=dict, comment="用户设置")

    # 时间戳
    created_at = Column(DateTime, server_default=func.now(), comment="注册时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def __repr__(self):
        return f"<User {self.username}>"
