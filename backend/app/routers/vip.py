from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from typing import Optional
from datetime import datetime, timedelta
from decimal import Decimal
from app.database import get_db
from app.models.vip_order import VipOrder, VipLevel
from app.models.user import User, UserLevel
from app.schemas.vip import VipOrderCreate, VipOrderResponse, VipStatusResponse
from app.routers.user import get_current_user
import uuid

router = APIRouter(prefix="/api/v1/vip", tags=["VIP管理"])

# VIP价格配置
VIP_PRICES = {
    "monthly": Decimal("30.00"),  # 月费30元
    "yearly": Decimal("300.00"),   # 年费300元
}


@router.get("/status", response_model=VipStatusResponse)
async def get_vip_status(
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取VIP状态"""
    is_vip = False
    vip_level = "none"
    days_remaining = 0
    
    if current_user.vip_expire_time:
        if current_user.vip_expire_time > datetime.now():
            is_vip = True
            days_remaining = (current_user.vip_expire_time - datetime.now()).days
            vip_level = "monthly" if days_remaining <= 30 else "yearly"
        else:
            # VIP已过期，重置等级
            current_user.level = UserLevel.MEMBER
            current_user.vip_expire_time = None
            await db.commit()
    
    return VipStatusResponse(
        is_vip=is_vip,
        vip_level=vip_level,
        expire_time=current_user.vip_expire_time,
        days_remaining=days_remaining
    )


@router.get("/orders", response_model=dict)
async def get_vip_orders(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取VIP订单列表"""
    query = select(VipOrder).where(
        VipOrder.user_id == current_user.id
    ).order_by(VipOrder.created_at.desc())
    
    from sqlalchemy import func
    count_result = await db.execute(
        select(func.count(VipOrder.id)).where(VipOrder.user_id == current_user.id)
    )
    total = count_result.scalar()
    
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    orders = result.scalars().all()
    
    return {
        "total": total,
        "page": page,
        "page_size": page_size,
        "items": [VipOrderResponse.model_validate(o) for o in orders]
    }


@router.post("/create-order", response_model=VipOrderResponse)
async def create_vip_order(
    order_data: VipOrderCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建VIP订单"""
    if order_data.vip_level not in VIP_PRICES:
        raise HTTPException(status_code=400, detail="无效的VIP等级")
    
    # 生成订单号
    order_no = f"VIP{datetime.now().strftime('%Y%m%d%H%M%S')}{uuid.uuid4().hex[:8].upper()}"
    
    # 计算时长
    duration_days = order_data.duration_days
    if order_data.vip_level == "monthly":
        duration_days = 30
    elif order_data.vip_level == "yearly":
        duration_days = 365
    
    order = VipOrder(
        order_no=order_no,
        user_id=current_user.id,
        vip_level=VipLevel(order_data.vip_level),
        amount=VIP_PRICES[order_data.vip_level],
        duration_days=duration_days,
        payment_method=order_data.payment_method,
        status="pending"
    )
    db.add(order)
    await db.commit()
    await db.refresh(order)
    
    return VipOrderResponse.model_validate(order)


@router.post("/{order_id}/pay", response_model=VipOrderResponse)
async def pay_vip_order(
    order_id: int,
    transaction_id: Optional[str] = Query(None, description="支付流水号"),
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """支付VIP订单"""
    result = await db.execute(
        select(VipOrder).where(
            VipOrder.id == order_id,
            VipOrder.user_id == current_user.id
        )
    )
    order = result.scalar_one_or_none()
    
    if not order:
        raise HTTPException(status_code=404, detail="订单不存在")
    
    if order.status == "paid":
        raise HTTPException(status_code=400, detail="订单已支付")
    
    # 更新订单状态
    order.status = "paid"
    order.paid_at = datetime.now()
    if transaction_id:
        order.transaction_id = transaction_id
    
    # 计算VIP有效期
    now = datetime.now()
    if current_user.vip_expire_time and current_user.vip_expire_time > now:
        # 续费：在当前VIP到期时间基础上增加
        new_expire_time = current_user.vip_expire_time + timedelta(days=order.duration_days)
    else:
        # 新购：从现在开始计算
        new_expire_time = now + timedelta(days=order.duration_days)
    
    current_user.vip_expire_time = new_expire_time
    current_user.level = UserLevel.VIP
    
    await db.commit()
    await db.refresh(order)
    
    return VipOrderResponse.model_validate(order)


@router.post("/{order_id}/cancel", response_model=VipOrderResponse)
async def cancel_vip_order(
    order_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """取消VIP订单"""
    result = await db.execute(
        select(VipOrder).where(
            VipOrder.id == order_id,
            VipOrder.user_id == current_user.id
        )
    )
    order = result.scalar_one_or_none()
    
    if not order:
        raise HTTPException(status_code=404, detail="订单不存在")
    
    if order.status == "paid":
        raise HTTPException(status_code=400, detail="已支付的订单不能取消")
    
    order.status = "cancelled"
    await db.commit()
    await db.refresh(order)
    
    return VipOrderResponse.model_validate(order)


@router.get("/prices")
async def get_vip_prices():
    """获取VIP价格"""
    return {
        "monthly": {
            "price": float(VIP_PRICES["monthly"]),
            "currency": "CNY",
            "duration_days": 30,
            "features": ["专属头像框", "VIP专属表情", "经验加成20%"]
        },
        "yearly": {
            "price": float(VIP_PRICES["yearly"]),
            "currency": "CNY",
            "duration_days": 365,
            "features": ["专属头像框", "VIP专属表情", "经验加成50%", "专属称号", "优先客服"]
        }
    }
