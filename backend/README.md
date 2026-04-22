# 洛克世界频道 - 后端服务

## 项目说明

洛克王国非官方论坛后端API服务

## 技术栈

- **框架**: FastAPI
- **数据库**: SQLite
- **认证**: JWT (简化版)

## 目录结构

```
backend/
├── app/
│   ├── models/          # 数据库模型
│   ├── routers/         # API路由
│   ├── schemas/         # Pydantic schemas
│   ├── main.py          # 应用入口
│   ├── config.py       # 配置文件
│   └── database.py      # 数据库配置
├── requirements.txt
└── README.md
```

## 安装

```bash
pip install -r requirements.txt
```

## 运行

```bash
cd backend
uvicorn app.main:app --reload --port 8000
```

## API文档

启动后访问: http://localhost:8000/docs

## 功能模块

### 1. 宠物查询模块
- `GET /api/v1/pets/` - 获取宠物列表
- `GET /api/v1/pets/{id}` - 获取宠物详情
- `GET /api/v1/pets/types/list` - 获取属性类型列表
- `POST /api/v1/pets/compare` - 宠物对比
- `GET /api/v1/pets/{id}/element-advantage` - 属性克制关系

### 2. 论坛模块
- `GET /api/v1/posts/` - 获取帖子列表
- `POST /api/v1/posts/` - 创建帖子
- `GET /api/v1/posts/{id}` - 获取帖子详情
- `GET /api/v1/comments/post/{post_id}` - 获取帖子评论
- `POST /api/v1/comments/` - 创建评论

### 3. 用户模块
- `POST /api/v1/users/` - 注册用户
- `POST /api/v1/users/login` - 用户登录
- `GET /api/v1/users/me` - 获取当前用户信息
- `POST /api/v1/users/{id}/follow` - 关注用户

### 4. 阵容推荐模块
- `GET /api/v1/lineups/` - 获取阵容列表
- `POST /api/v1/lineups/` - 创建阵容
- `GET /api/v1/lineups/featured` - 获取精选阵容

### 5. VIP管理模块
- `GET /api/v1/vip/status` - 获取VIP状态
- `POST /api/v1/vip/create-order` - 创建VIP订单
- `GET /api/v1/vip/prices` - 获取VIP价格

### 6. 世界频道
- `GET /api/v1/chat/channel/{channel}` - 获取频道消息
- `POST /api/v1/chat/` - 发送消息
- `WS /ws/chat/{channel}` - WebSocket实时消息

### 7. 分类模块
- `GET /api/v1/categories/` - 获取分类列表
- `POST /api/v1/categories/` - 创建分类

## 第三方登录

### 微信登录
- `POST /api/v1/auth/wechat/login` - 微信授权登录

### QQ登录
- `POST /api/v1/auth/qq/login` - QQ登录

## 开发说明

1. 数据库会自动创建（使用SQLite）
2. 所有API均需认证（部分除外）
3. 认证方式：在Header中传递 `token` 参数，值为用户ID
