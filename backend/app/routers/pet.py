from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from typing import Optional, List
from app.database import get_db
from app.models.pet import Pet, ElementType
from app.models.lineup import Lineup
from app.schemas.pet import (
    PetCreate, PetUpdate, PetResponse, PetListResponse,
    PetCompareQuery, PetCompareResponse, ElementAdvantageResponse,
    LineupRecommendationResponse
)

router = APIRouter(prefix="/api/v1/pets", tags=["宠物"])


# 属性克制关系映射
ELEMENT_ADVANTAGES = {
    "fire": ["grass", "ice", "bug", "steel"],
    "water": ["fire", "ground", "rock"],
    "grass": ["water", "ground", "rock"],
    "electric": ["water", "flying"],
    "ice": ["grass", "ground", "flying", "dragon"],
    "fighting": ["normal", "ice", "rock", "dark", "steel"],
    "poison": ["grass", "fairy"],
    "ground": ["fire", "electric", "poison", "rock", "steel"],
    "flying": ["grass", "fighting", "bug"],
    "psychic": ["fighting", "poison"],
    "bug": ["grass", "psychic", "dark"],
    "rock": ["fire", "ice", "flying", "bug"],
    "ghost": ["psychic", "ghost"],
    "dragon": ["dragon"],
    "dark": ["psychic", "ghost"],
    "steel": ["fire", "water", "electric", "ice", "rock"],
    "fairy": ["fighting", "dragon", "dark"],
    "normal": [],
    "light": ["dark"],
}


async def get_pet_by_id(db: AsyncSession, pet_id: int) -> Optional[Pet]:
    """获取宠物"""
    result = await db.execute(select(Pet).where(Pet.id == pet_id))
    return result.scalar_one_or_none()


async def get_pets_by_ids(db: AsyncSession, pet_ids: List[int]) -> List[Pet]:
    """批量获取宠物"""
    result = await db.execute(select(Pet).where(Pet.id.in_(pet_ids)))
    return list(result.scalars().all())


@router.get("/", response_model=PetListResponse)
async def list_pets(
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    element_type: Optional[str] = Query(None, description="属性类型"),
    rarity: Optional[str] = Query(None, description="稀有度"),
    keyword: Optional[str] = Query(None, description="搜索关键词"),
    db: AsyncSession = Depends(get_db)
):
    """获取宠物列表 - 兼容Android ApiResponse格式"""
    query = select(Pet)
    
    # 过滤条件
    if element_type:
        query = query.where(Pet.element_type == element_type)
    if rarity:
        query = query.where(Pet.rarity == rarity)
    if keyword:
        query = query.where(Pet.name.contains(keyword))
    
    # 统计总数
    count_result = await db.execute(query)
    total = len(count_result.scalars().all())
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    pets = result.scalars().all()
    
    # Android兼容格式
    return PetListResponse(
        code=200,
        message="success",
        total=total,
        page=page,
        page_size=page_size,
        data={
            "items": [PetResponse.model_validate(p) for p in pets],
            "total": total
        }
    )


@router.get("/types/list")
async def list_element_types():
    """获取所有属性类型列表"""
    return {
        "types": [e.value for e in ElementType],
        "advantages": ELEMENT_ADVANTAGES
    }


@router.get("/{pet_id}", response_model=PetResponse)
async def get_pet(pet_id: int, db: AsyncSession = Depends(get_db)):
    """获取宠物详情"""
    pet = await get_pet_by_id(db, pet_id)
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    return PetResponse.model_validate(pet)


@router.get("/no/{pet_no}", response_model=PetResponse)
async def get_pet_by_no(pet_no: str, db: AsyncSession = Depends(get_db)):
    """根据宠物编号获取宠物"""
    result = await db.execute(select(Pet).where(Pet.pet_no == pet_no))
    pet = result.scalar_one_or_none()
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    return PetResponse.model_validate(pet)


@router.post("/", response_model=PetResponse, status_code=201)
async def create_pet(pet_data: PetCreate, db: AsyncSession = Depends(get_db)):
    """创建宠物"""
    # 检查编号是否已存在
    result = await db.execute(select(Pet).where(Pet.pet_no == pet_data.pet_no))
    if result.scalar_one_or_none():
        raise HTTPException(status_code=400, detail="宠物编号已存在")
    
    pet = Pet(**pet_data.model_dump())
    db.add(pet)
    await db.commit()
    await db.refresh(pet)
    return PetResponse.model_validate(pet)


@router.put("/{pet_id}", response_model=PetResponse)
async def update_pet(pet_id: int, pet_data: PetUpdate, db: AsyncSession = Depends(get_db)):
    """更新宠物"""
    pet = await get_pet_by_id(db, pet_id)
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    
    update_data = pet_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(pet, key, value)
    
    await db.commit()
    await db.refresh(pet)
    return PetResponse.model_validate(pet)


@router.delete("/{pet_id}", status_code=204)
async def delete_pet(pet_id: int, db: AsyncSession = Depends(get_db)):
    """删除宠物"""
    pet = await get_pet_by_id(db, pet_id)
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    
    await db.delete(pet)
    await db.commit()


@router.get("/{pet_id}/element-advantage", response_model=ElementAdvantageResponse)
async def get_element_advantages(pet_id: int, db: AsyncSession = Depends(get_db)):
    """获取属性克制关系"""
    pet = await get_pet_by_id(db, pet_id)
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    
    element = pet.element_type
    advantages = ELEMENT_ADVANTAGES.get(element, [])
    
    # 计算被克制的属性
    disadvantages = []
    for elem, weak_list in ELEMENT_ADVANTAGES.items():
        if element in weak_list:
            disadvantages.append(elem)
    
    return ElementAdvantageResponse(
        pet_id=pet_id,
        element_type=element,
        advantages=advantages,
        disadvantages=disadvantages
    )


@router.get("/search", response_model=PetListResponse)
async def search_pets(
    keyword: Optional[str] = Query(None, description="搜索关键词"),
    element: Optional[str] = Query(None, description="属性类型"),
    blood_line: Optional[str] = Query(None, description="血脉/系别"),
    sort_by: Optional[str] = Query("id", description="排序字段"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页数量"),
    db: AsyncSession = Depends(get_db)
):
    """高级搜索宠物"""
    query = select(Pet)
    
    if keyword:
        query = query.where(Pet.name.contains(keyword))
    if element:
        query = query.where(Pet.element_type == element)
    if blood_line:
        query = query.where(Pet.blood_line == blood_line)
    
    # 排序
    sort_column = getattr(Pet, sort_by, Pet.id)
    query = query.order_by(sort_column)
    
    # 统计总数
    count_result = await db.execute(query)
    total = len(count_result.scalars().all())
    
    # 分页
    query = query.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(query)
    pets = result.scalars().all()
    
    return PetListResponse(
        total=total,
        page=page,
        page_size=page_size,
        items=[PetResponse.model_validate(p) for p in pets]
    )


@router.post("/compare", response_model=PetCompareResponse)
async def compare_pets(query: PetCompareQuery, db: AsyncSession = Depends(get_db)):
    """对比多个宠物"""
    pets = await get_pets_by_ids(db, query.pet_ids)
    if not pets:
        raise HTTPException(status_code=404, detail="未找到要对比的宠物")
    return PetCompareResponse(pets=[PetResponse.model_validate(p) for p in pets])


@router.get("/{pet_id}/compare/{other_pet_id}")
async def compare_two_pets(
    pet_id: int,
    other_pet_id: int,
    db: AsyncSession = Depends(get_db)
):
    """对比两个宠物 - 兼容Android客户端"""
    pets = await get_pets_by_ids(db, [pet_id, other_pet_id])
    if len(pets) != 2:
        raise HTTPException(status_code=404, detail="宠物不存在")
    return {"pets": [PetResponse.model_validate(p) for p in pets],
            "code": 200, "message": "success"}


@router.get("/{pet_id}/compare/{other_pet_id}")
async def compare_two_pets(
    pet_id: int,
    other_pet_id: int,
    db: AsyncSession = Depends(get_db)
):
    """对比两个宠物 - Android兼容端点"""
    pets = await get_pets_by_ids(db, [pet_id, other_pet_id])
    if len(pets) != 2:
        raise HTTPException(status_code=404, detail="宠物不存在")
    
    return {
        "code": 200,
        "message": "success",
        "data": {
            "pets": [PetResponse.model_validate(p) for p in pets]
        }
    }


@router.get("/{pet_id}/recommendations", response_model=List[LineupRecommendationResponse])
async def get_lineup_recommendations(
    pet_id: int,
    limit: int = Query(5, ge=1, le=20, description="返回数量"),
    db: AsyncSession = Depends(get_db)
):
    """获取包含指定宠物的推荐阵容"""
    pet = await get_pet_by_id(db, pet_id)
    if not pet:
        raise HTTPException(status_code=404, detail="宠物不存在")
    
    # 查询包含该宠物的阵容
    result = await db.execute(
        select(Lineup)
        .where(Lineup.related_pet_ids.contains([pet_id]))
        .where(Lineup.is_public == 1)
        .order_by(Lineup.likes.desc())
        .limit(limit)
    )
    lineups = result.scalars().all()
    
    return [LineupRecommendationResponse.model_validate(l) for l in lineups]
