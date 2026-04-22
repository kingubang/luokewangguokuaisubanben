from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func
from typing import Optional, List
from app.database import get_db
from app.models.lineup import Lineup
from app.models.user import User
from app.schemas.lineup import LineupCreate, LineupUpdate, LineupResponse, LineupListResponse
from app.routers.user import get_current_user

router = APIRouter(prefix="/api/v1/lineups", tags=["阵容推荐"])


async def get_lineup_by_id(db: AsyncSession, lineup_id: int) -> Optional[Lineup]:
    """获取阵容"""
    result = await db.execute(select(Lineup).where(Lineup.id == lineup_id))
    return result.scalar_one_or_none()


@router.get("/", response_model=LineupListResponse)
async def list_lineups(
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    keyword: Optional[str] = Query(None, description="搜索关键词"),
    tag: Optional[str] = Query(None, description="标签筛选"),
    pet_id: Optional[int] = Query(None, description="包含的宠物ID"),
    sort_by: Optional[str] = Query("created_at", description="排序字段"),
    db: AsyncSession = Depends(get_db)
):
    """获取阵容列表"""
    query = select(Lineup).where(Lineup.is_public == 1)
    
    if keyword:
        query = query.where(
            Lineup.name.contains(keyword) | 
            Lineup.description.contains(keyword)
        )
    if pet_id:
        query = query.where(Lineup.related_pet_ids.contains([pet_id]))
    
    # 排序
    if sort_by == "likes":
        query = query.order_by(Lineup.likes.desc())
    elif sort_by == "usage":
        query = query.order_by(Lineup.usage_count.desc())
    else:
        query = query.order_by(Lineup.created_at.desc())
    
    # 统计总数
    count_query = select(func.count(Lineup.id)).where(Lineup.is_public == 1)
    if keyword:
        count_query = count_query.where(
            Lineup.name.contains(keyword) | 
            Lineup.description.contains(keyword)
        )
    count_result = await db.execute(count_query)
    total = count_result.scalar()
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    lineups = result.scalars().all()
    
    return LineupListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[LineupResponse.model_validate(l) for l in lineups]
    )


@router.get("/featured", response_model=LineupListResponse)
async def get_featured_lineups(
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    db: AsyncSession = Depends(get_db)
):
    """获取精选阵容"""
    query = select(Lineup).where(
        Lineup.is_public == 1,
        Lineup.is_featured == 1
    ).order_by(Lineup.likes.desc())
    
    count_result = await db.execute(
        select(func.count(Lineup.id)).where(
            Lineup.is_public == 1,
            Lineup.is_featured == 1
        )
    )
    total = count_result.scalar()
    
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    lineups = result.scalars().all()
    
    return LineupListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[LineupResponse.model_validate(l) for l in lineups]
    )


@router.get("/{lineup_id}", response_model=LineupResponse)
async def get_lineup(lineup_id: int, db: AsyncSession = Depends(get_db)):
    """获取阵容详情"""
    lineup = await get_lineup_by_id(db, lineup_id)
    if not lineup:
        raise HTTPException(status_code=404, detail="阵容不存在")
    
    # 增加浏览数
    lineup.views += 1
    await db.commit()
    
    return LineupResponse.model_validate(lineup)


@router.post("/", response_model=LineupResponse, status_code=201)
async def create_lineup(
    lineup_data: LineupCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建阵容"""
    # 提取宠物ID
    pet_ids = [p.get("pet_id") for p in lineup_data.pets if p.get("pet_id")]
    
    lineup = Lineup(
        **lineup_data.model_dump(),
        user_id=current_user.id,
        related_pet_ids=pet_ids
    )
    db.add(lineup)
    await db.commit()
    await db.refresh(lineup)
    return LineupResponse.model_validate(lineup)


@router.put("/{lineup_id}", response_model=LineupResponse)
async def update_lineup(
    lineup_id: int,
    lineup_data: LineupUpdate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新阵容"""
    lineup = await get_lineup_by_id(db, lineup_id)
    if not lineup:
        raise HTTPException(status_code=404, detail="阵容不存在")
    
    if lineup.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权修改此阵容")
    
    update_data = lineup_data.model_dump(exclude_unset=True)
    
    # 如果更新了宠物列表，重新计算宠物ID
    if "pets" in update_data:
        pet_ids = [p.get("pet_id") for p in update_data["pets"] if p.get("pet_id")]
        update_data["related_pet_ids"] = pet_ids
    
    for key, value in update_data.items():
        setattr(lineup, key, value)
    
    await db.commit()
    await db.refresh(lineup)
    return LineupResponse.model_validate(lineup)


@router.delete("/{lineup_id}", status_code=204)
async def delete_lineup(
    lineup_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """删除阵容"""
    lineup = await get_lineup_by_id(db, lineup_id)
    if not lineup:
        raise HTTPException(status_code=404, detail="阵容不存在")
    
    if lineup.user_id != current_user.id and current_user.level != "admin":
        raise HTTPException(status_code=403, detail="无权删除此阵容")
    
    await db.delete(lineup)
    await db.commit()


@router.post("/{lineup_id}/like")
async def like_lineup(
    lineup_id: int,
    db: AsyncSession = Depends(get_db)
):
    """点赞阵容"""
    lineup = await get_lineup_by_id(db, lineup_id)
    if not lineup:
        raise HTTPException(status_code=404, detail="阵容不存在")
    
    lineup.likes += 1
    await db.commit()
    
    return {"message": "点赞成功", "likes": lineup.likes}


@router.post("/{lineup_id}/use")
async def use_lineup(
    lineup_id: int,
    db: AsyncSession = Depends(get_db)
):
    """使用阵容（复制）"""
    lineup = await get_lineup_by_id(db, lineup_id)
    if not lineup:
        raise HTTPException(status_code=404, detail="阵容不存在")
    
    lineup.usage_count += 1
    await db.commit()
    
    return {"message": "使用成功", "usage_count": lineup.usage_count}


@router.get("/user/{user_id}", response_model=LineupListResponse)
async def get_user_lineups(
    user_id: int,
    page: int = Query(1, ge=1),
    page_size: int = Query(20, ge=1, le=100),
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取用户的阵容列表"""
    query = select(Lineup)
    
    # 用户只能看自己的私有阵容，其他人的只能看公开的
    if user_id == current_user.id:
        pass  # 可以看所有
    else:
        query = query.where(Lineup.is_public == 1)
    
    query = query.where(Lineup.user_id == user_id).order_by(Lineup.created_at.desc())
    
    count_result = await db.execute(
        select(func.count(Lineup.id)).where(Lineup.user_id == user_id)
    )
    total = count_result.scalar()
    
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    lineups = result.scalars().all()
    
    return LineupListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[LineupResponse.model_validate(l) for l in lineups]
    )
