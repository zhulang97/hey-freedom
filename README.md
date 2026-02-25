# 喂自由

为退休倒数，为自由生活

## 项目介绍

一款治愈系打工人工具，帮助你：
- 退休倒计时 - 清晰看到距离自由还有多远
- 自由树洞 - 记录生活、释放压力
- 自由基金 - 规划退休存款
- 愿望清单 - 记录自由后的梦想

## 技术栈

### 前端
- Uni-app (Vue3 + TypeScript)
- Pinia 状态管理

### 后端
- Java 17 + Spring Boot 3.x
- MyBatis-Plus
- MySQL 8.0

## 快速开始

### 1. 环境准备
- Node.js 18+
- Java 17+
- Docker & Docker Compose

### 2. 配置环境变量

复制 `.env.example` 为 `.env` 并填写配置：

```bash
cp .env.example .env
```

需要配置：
- MySQL 密码
- 百度内容审核 API（可选）
- 微信小程序 AppID 和 AppSecret（可选）

### 3. 启动服务

```bash
# 启动 MySQL 和后端服务
docker-compose up -d

# 进入后端容器构建项目
docker-compose exec backend mvn clean package -DskipTests
docker-compose restart backend
```

### 4. 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 运行小程序
npm run dev:mp-weixin

# 运行 H5
npm run dev:h5
```

## 功能说明

### 首页
- 首次进入设置生日、性别、退休年龄
- 显示倒计时、人生进度条、退休进度条

### 自由树洞
- 发布文字、图片、心情
- 支持公开/私密模式
- 自动内容审核

### 自由基金
- 设置存钱目标和每月金额
- 记录存款
- 统计累计、月均

### 我的
- 愿望清单
- 主题切换
- 壁纸生成

## 目录结构

```
hey-freedom/
├── frontend/           # 前端项目
│   ├── pages/         # 页面
│   ├── components/    # 组件
│   ├── store/         # 状态管理
│   ├── api/           # API
│   └── utils/         # 工具函数
├── backend/           # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/heyfreedom/
│   │       │       ├── config/     # 配置
│   │       │       ├── controller/ # 控制器
│   │       │       ├── service/    # 业务逻辑
│   │       │       ├── mapper/     # 数据访问
│   │       │       ├── entity/      # 实体类
│   │       │       └── dto/        # 数据传输对象
│   │       └── resources/           # 资源配置
│   └── Dockerfile
├── init.sql           # 数据库初始化
├── docker-compose.yml # Docker编排
└── .env.example       # 环境变量示例
```

## API 文档

### 用户模块
- `POST /api/user/login` - 微信登录
- `GET /api/user/info` - 获取用户信息
- `PUT /api/user/profile` - 更新用户资料

### 树洞模块
- `GET /api/treehole/public` - 获取公开树洞
- `GET /api/treehole/mine` - 获取我的树洞
- `POST /api/treehole/publish` - 发布树洞
- `POST /api/treehole/{id}/like` - 点赞
- `POST /api/treehole/{id}/comment` - 评论

### 基金模块
- `GET /api/fund/stats` - 获取基金统计
- `GET /api/fund/records` - 获取记录列表
- `POST /api/fund/record` - 添加记录

## 配置说明

### 百度内容审核
1. 访问 [百度智能云](https://cloud.baidu.com/)
2. 创建应用，获取 API Key 和 Secret Key
3. 填写到 `.env` 文件

### 微信小程序
1. 在微信公众平台注册小程序
2. 获取 AppID 和 AppSecret
3. 填写到 `.env` 文件

## License

MIT
