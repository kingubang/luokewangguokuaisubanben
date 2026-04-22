from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func
from typing import Optional, List
from app.database import get_db
from app.models.category import Category
from app.schemas.category import CategoryCreate, CategoryUpdate, CategoryResponse
from app.routers.user import get_current_user
from app.models.user import User

router = APIRouter(prefix="/api/v1/categories", tags=["分类"])


async def get_category_by_id(db: AsyncSession, category_id: int) -> Optional[Category]:
    """获取分类"""
    result = await db.execute(select(Category).where(Category.id == category_id))
    return result.scalar_one_or_none()


@router.get("/", response_model=List[CategoryResponse])
async def list_categories(
    include_hidden: bool = Query(False, description="包含隐藏分类"),
    db: AsyncSession = Depends(get_db)
):
    """获取分类列表"""
    query = select(Category)
    
    if not include_hidden:
        query = query.where(Category.is_show == True)
    
    query = query.order_by(Category.sort_order, Category.id)
    result = await db.execute(query)
    categories = result.scalars().all()
    
    # 构建树形结构
    return _build_category_tree(categories)


def _build_category_tree(categories: List[Category]) -> List[CategoryResponse]:
    """构建分类树"""
    category_dict = {}
    for cat in categories:
        cat_response = CategoryResponse.model_validate(cat)
        cat_response.children = []
        category_dict[cat.id] = cat_response
    
    root_categories = []
    for cat in categories:
        cat_response = category_dict[cat.id]
        if cat.parent_id and cat.parent_id in category_dict:
            category_dict[cat.parent_id].children.append(cat_response)
        else:
            root_categories.append(cat_response)
    
    return root_categories


@router.get("/{category_id}", response_model=CategoryResponse)
async def get_category(category_id: int, db: AsyncSession = Depends(get_db)):
    """获取分类详情"""
    category = await get_category_by_id(db, category_id)
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    return CategoryResponse.model_validate(category)


@router.post("/", response_model=CategoryResponse, status_code=201)
async def create_category(
    category_data: CategoryCreate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建分类"""
    if current_user.level != "admin":
        raise HTTPException(status_code=403, detail="需要管理员权限")
    
    # 如果有父分类，检查父分类是否存在
    if category_data.parent_id:
        parent = await get_category_by_id(db, category_data.parent_id)
        if not parent:
            raise HTTPException(status_code=400, detail="父分类不存在")
    
    category = Category(**category_data.model_dump())
    db.add(category)
    await db.commit()
    await db.refresh(category)
    return CategoryResponse.model_validate(category)


@router.put("/{category_id}", response_model=CategoryResponse)
async def update_category(
    category_id: int,
    category_data: CategoryUpdate,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新分类"""
    if current_user.level != "admin":
        raise HTTPException(status_code=403, detail="需要管理员权限")
    
    category = await get_category_by_id(db, category_id)
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    
    update_data = category_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(category, key, value)
    
    await db.commit()
    await db.refresh(category)
    return CategoryResponse.model_validate(category)


@router.delete("/{category_id}", status_code=204)
async def delete_category(
    category_id: int,
    current_user: User = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """删除分类"""
    if current_user.level != "admin":
        raise HTTPException(status_code=403, detail="需要管理员权限")
    
    category = await get_category_by_id(db, category_id)
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    
    # 检查是否有子分类
    result = await db.execute(
        select(func.count(Category.id)).where(Category.parent_id == category_id)
    )
    if result.scalar() > 0:
        raise HTTPException(status_code=400, detail="请先删除子分类")
    
    await db.delete(category)
    await db.commit()
