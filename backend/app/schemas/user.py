from pydantic import BaseModel, Field, EmailStr
from typing import Optional, List
from datetime import datetime


class UserBase(BaseModel):
    """用户基础schema"""
    username: str = Field(..., min_length=3, max_length=50, description="用户名")
    email: Optional[EmailStr] = Field(None, description="邮箱")
    phone: Optional[str] = Field(None, description="手机号")
    nickname: Optional[str] = Field(None, max_length=50, description="昵称")
    bio: Optional[str] = Field(None, max_length=500, description="个人简介")


class UserCreate(UserBase):
    """创建用户"""
    password: str = Field(..., min_length=6, description="密码")


class UserUpdate(BaseModel):
    """更新用户"""
    nickname: Optional[str] = Field(None, max_length=50, description="昵称")
    avatar_url: Optional[str] = Field(None, description="头像URL")
    bio: Optional[str] = Field(None, max_length=500, description="个人简介")
    phone: Optional[str] = Field(None, description="手机号")
    settings: Optional[dict] = Field(None, description="用户设置")


class UserLogin(BaseModel):
    """用户登录"""
    username: str = Field(..., description="用户名")
    password: str = Field(..., description="密码")


class UserResponse(UserBase):
    """用户响应"""
    id: int
    level: str
    experience: int = 0
    coin: int = 0
    post_count: int = 0
    comment_count: int = 0
    like_count: int = 0
    is_verified: bool = False
    is_active: bool = True
    is_banned: bool = False
    is_muted: bool = False
    vip_expire_time: Optional[datetime] = None
    created_at: Optional[datetime] = None

    class Config:
        from_attributes = True


class UserBrief(BaseModel):
    """用户简要信息"""
    id: int
    username: str
    nickname: Optional[str] = None
    avatar_url: Optional[str] = None
    level: str = "newbie"
    is_verified: bool = False

    class Config:
        from_attributes = True


class TokenResponse(BaseModel):
    """Token响应"""
    access_token: str
    refresh_token: str
    token_type: str = "bearer"
    expires_in: int  # 过期时间（秒）


class WechatLoginRequest(BaseModel):
    """微信登录请求"""
    code: str = Field(..., description="微信授权code")


class QQLoginRequest(BaseModel):
    """QQ登录请求"""
    access_token: str = Field(..., description="QQ访问令牌")
    openid: str = Field(..., description="QQ OpenID")
