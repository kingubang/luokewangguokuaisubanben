from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func
from typing import Optional
from passlib.context import CryptContext
from app.database import get_db
from app.models.user import User, UserLevel
from app.models.user_follow import UserFollow
from app.schemas.user import (
    UserCreate, UserUpdate, UserResponse, UserLogin,
    TokenResponse, UserBrief
)

router = APIRouter(prefix="/api/v1/users", tags=["用户"])

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")


def verify_password(plain_password: str, hashed_password: str) -> bool:
    """验证密码"""
    return pwd_context.verify(plain_password, hashed_password)


def get_password_hash(password: str) -> str:
    """哈希密码"""
    return pwd_context.hash(password)


async def get_user_by_id(db: AsyncSession, user_id: int) -> Optional[User]:
    """获取用户"""
    result = await db.execute(select(User).where(User.id == user_id))
    return result.scalar_one_or_none()


async def get_user_by_username(db: AsyncSession, username: str) -> Optional[User]:
    """根据用户名获取用户"""
    result = await db.execute(select(User).where(User.username == username))
    return result.scalar_one_or_none()


async def get_current_user(
    token: str = Query(..., description="访问令牌"),
    db: AsyncSession = Depends(get_db)
) -> User:
    """获取当前用户（简化版，实际应验证JWT）"""
    # 简化处理：token 即为用户ID
    try:
        user_id = int(token)
        user = await get_user_by_id(db, user_id)
        if not user:
            raise HTTPException(status_code=401, detail="用户不存在")
        if user.is_banned:
            raise HTTPException(status_code=403, detail="用户已被封禁")
        return user
    except ValueError:
        raise HTTPException(status_code=401, detail="无效的令牌")


@router.get("/", response_model=dict)
async def list_users(
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    keyword: Optional[str] = Query(None, description="搜索关键词"),
    db: AsyncSession = Depends(get_db)
):
    """获取用户列表"""
    query = select(User)
    
    if keyword:
        query = query.where(User.username.contains(keyword) | User.nickname.contains(keyword))
    
    # 统计总数
    count_result = await db.execute(select(func.count(User.id)))
    total = count_result.scalar()
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    users = result.scalars().all()
    
    return {
        "total": total,
        "page": page,
        "page_size": page_size,
        "items": [UserResponse.model_validate(u) for u in users]
    }


@router.get("/{user_id}", response_model=UserResponse)
async def get_user(user_id: int, db: AsyncSession = Depends(get_db)):
    """获取用户详情"""
    user = await get_user_by_id(db, user_id)
    if not user:
        raise HTTPException(status_code=404, detail="用户不存在")
    return UserResponse.model_validate(user)


@router.get("/{user_id}/brief", response_model=UserBrief)
async def get_user_brief(user_id: int, db: AsyncSession = Depends(get_db)):
    """获取用户简要信息"""
    user = await get_user_by_id(db, user_id)
    if not user:
        raise HTTPException(status_code=404, detail="用户不存在")
    return UserBrief.model_validate(user)


@router.post("/", response_model=UserResponse, status_code=201)
async def create_user(user_data: UserCreate, db: AsyncSession = Depends(get_db)):
    """注册用户"""
    # 检查用户名是否存在
    if await get_user_by_username(db, user_data.username):
        raise HTTPException(status_code=400, detail="用户名已存在")
    
    # 检查邮箱是否存在
    if user_data.email:
        result = await db.execute(select(User).where(User.email == user_data.email))
        if result.scalar_one_or_none():
            raise HTTPException(status_code=400, detail="邮箱已存在")
    
    user = User(
        username=user_data.username,
        email=user_data.email,
        phone=user_data.phone,
        nickname=user_data.nickname or user_data.username,
        password_hash=get_password_hash(user_data.password),
        bio=user_data.bio
    )
    db.add(user)
    await db.commit()
    await db.refresh(user)
    return UserResponse.model_validate(user)


@router.post("/login", response_model=TokenResponse)
async def login(login_data: UserLogin, db: AsyncSession = Depends(get_db)):
    """用户登录"""
    user = await get_user_by_username(db, login_data.username)
    if not user:
        raise HTTPException(status_code=401, detail="用户名或密码错误")
    
    if not verify_password(login_data.password, user.password_hash):
        raise HTTPException(status_code=401, detail="用户名或密码错误")
    
    if user.is_banned:
        raise HTTPException(status_code=403, detail="用户已被封禁")
    
    # 生成简化令牌（实际应使用JWT）
    access_token = str(user.id)
    refresh_token = f"refresh_{user.id}"
    
    return TokenResponse(
        access_token=access_token,
        refresh_token=refresh_token,
        expires_in=60 * 60 * 24  # 24小时
    )


@router.put("/me", response_model=UserResponse)
async def update_current_user(
    user_data: UserUpdate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新当前用户信息"""
    update_data = user_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(current_user, key, value)
    
    await db.commit()
    await db.refresh(current_user)
    return UserResponse.model_validate(current_user)


@router.get("/me", response_model=UserResponse)
async def get_current_user_info(current_user: User = Depends(get_current_user)):
    """获取当前用户信息"""
    return UserResponse.model_validate(current_user)


@router.post("/{user_id}/follow")
async def follow_user(
    user_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """关注用户"""
    if user_id == current_user.id:
        raise HTTPException(status_code=400, detail="不能关注自己")
    
    # 检查目标用户是否存在
    target_user = await get_user_by_id(db, user_id)
    if not target_user:
        raise HTTPException(status_code=404, detail="用户不存在")
    
    # 检查是否已关注
    result = await db.execute(
        select(UserFollow).where(
            UserFollow.follower_id == current_user.id,
            UserFollow.following_id == user_id
        )
    )
    if result.scalar_one_or_none():
        raise HTTPException(status_code=400, detail="已关注该用户")
    
    follow = UserFollow(follower_id=current_user.id, following_id=user_id)
    db.add(follow)
    await db.commit()
    
    return {"message": "关注成功"}


@router.delete("/{user_id}/follow")
async def unfollow_user(
    user_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """取消关注用户"""
    result = await db.execute(
        select(UserFollow).where(
            UserFollow.follower_id == current_user.id,
            UserFollow.following_id == user_id
        )
    )
    follow = result.scalar_one_or_none()
    if not follow:
        raise HTTPException(status_code=400, detail="未关注该用户")
    
    await db.delete(follow)
    await db.commit()
    
    return {"message": "取消关注成功"}


@router.get("/{user_id}/followers")
async def get_user_followers(
    user_id: int,
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: AsyncSession = Depends(get_db)
):
    """获取用户粉丝列表"""
    result = await db.execute(
        select(UserFollow, User)
        .join(User, UserFollow.follower_id == User.id)
        .where(UserFollow.following_id == user_id)
        .offset((page - 1) * page_size)
        .limit(page_size)
    )
    rows = result.all()
    
    count_result = await db.execute(
        select(func.count(UserFollow.id)).where(UserFollow.following_id == user_id)
    )
    total = count_result.scalar()
    
    return {
        "total": total,
        "page": page,
        "page_size": page_size,
        "items": [UserBrief.model_validate(row[1]) for row in rows]
    }


@router.get("/{user_id}/following")
async def get_user_following(
    user_id: int,
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: AsyncSession = Depends(get_db)
):
    """获取用户关注列表"""
    result = await db.execute(
        select(UserFollow, User)
        .join(User, UserFollow.following_id == User.id)
        .where(UserFollow.follower_id == user_id)
        .offset((page - 1) * page_size)
        .limit(page_size)
    )
    rows = result.all()
    
    count_result = await db.execute(
        select(func.count(UserFollow.id)).where(UserFollow.follower_id == user_id)
    )
    total = count_result.scalar()
    
    return {
        "total": total,
        "page": page,
        "page_size": page_size,
        "items": [UserBrief.model_validate(row[1]) for row in rows]
    }
