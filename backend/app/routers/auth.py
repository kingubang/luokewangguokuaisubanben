from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from app.database import get_db
from app.models.user import User, UserLevel
from app.schemas.user import TokenResponse, WechatLoginRequest, QQLoginRequest
from app.routers.user import get_password_hash, verify_password, get_user_by_username
import httpx

router = APIRouter(prefix="/api/v1/auth", tags=["认证"])


@router.post("/wechat/login", response_model=TokenResponse)
async def wechat_login(
    login_data: WechatLoginRequest,
    db: AsyncSession = Depends(get_db)
):
    """微信登录"""
    # 微信接口调用（简化版）
    # 实际需要调用微信接口获取 openid
    async with httpx.AsyncClient() as client:
        try:
            response = await client.get(
                "https://api.weixin.qq.com/sns/jscode2session",
                params={
                    "appid": "your-appid",
                    "secret": "your-secret",
                    "js_code": login_data.code,
                    "grant_type": "authorization_code"
                }
            )
            data = response.json()
            openid = data.get("openid")
        except Exception:
            # 开发环境模拟
            openid = f"wechat_{login_data.code}"
    
    if not openid:
        raise HTTPException(status_code=400, detail="微信登录失败")
    
    # 查询或创建用户
    result = await db.execute(select(User).where(User.wechat_openid == openid))
    user = result.scalar_one_or_none()
    
    if not user:
        # 创建新用户
        user = User(
            username=f"wechat_{openid[:16]}",
            nickname=f"微信用户{openid[:8]}",
            wechat_openid=openid,
            wechat_unionid=data.get("unionid") if data else None,
            level=UserLevel.NEWBIE
        )
        db.add(user)
        await db.commit()
        await db.refresh(user)
    
    access_token = str(user.id)
    refresh_token = f"refresh_{user.id}"
    
    return TokenResponse(
        access_token=access_token,
        refresh_token=refresh_token,
        expires_in=60 * 60 * 24
    )


@router.post("/qq/login", response_model=TokenResponse)
async def qq_login(
    login_data: QQLoginRequest,
    db: AsyncSession = Depends(get_db)
):
    """QQ登录"""
    openid = login_data.openid
    
    # 查询或创建用户
    result = await db.execute(select(User).where(User.qq_openid == openid))
    user = result.scalar_one_or_none()
    
    if not user:
        # 创建新用户
        user = User(
            username=f"qq_{openid[:16]}",
            nickname=f"QQ用户{openid[:8]}",
            qq_openid=openid,
            level=UserLevel.NEWBIE
        )
        db.add(user)
        await db.commit()
        await db.refresh(user)
    
    access_token = str(user.id)
    refresh_token = f"refresh_{user.id}"
    
    return TokenResponse(
        access_token=access_token,
        refresh_token=refresh_token,
        expires_in=60 * 60 * 24
    )


@router.post("/refresh")
async def refresh_token(refresh_token: str = Query(...)):
    """刷新令牌"""
    if not refresh_token.startswith("refresh_"):
        raise HTTPException(status_code=401, detail="无效的刷新令牌")
    
    try:
        user_id = int(refresh_token.replace("refresh_", ""))
        access_token = str(user_id)
        new_refresh_token = f"refresh_{user_id}"
        return TokenResponse(
            access_token=access_token,
            refresh_token=new_refresh_token,
            expires_in=60 * 60 * 24
        )
    except ValueError:
        raise HTTPException(status_code=401, detail="无效的刷新令牌")
