# 忍者教学库 Demo（忍者必须死3 视频攻略站）

一个可直接运行、便于二次修改的全栈 Demo。前台按「分类 / 关卡(Boss) / 难度 / 关键词」精准检索教学视频，后台提供视频、分类、用户的完整增删改查。

---

## 1. 技术栈

| 层 | 技术 | 版本 |
| --- | --- | --- |
| 后端 | Spring Boot + MyBatis-Plus + JWT + Spring Data Redis | Spring Boot 3.3.5 / JDK **21** |
| 前端 | Vue 3 + Vite + Vue Router + Pinia + Element Plus | Vue 3.5 / Vite 6 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7 |
| 部署 | Docker + Docker Compose + Nginx | — |

> 目标 JDK 为 **21**；本机验证环境为 JDK 25，编译时通过 `--release 21` 产出 21 兼容字节码。Docker 镜像使用 `eclipse-temurin:21`。

---

## 2. 内置账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 管理员 ADMIN | 可进入 `/admin` 后台，拥有全部 CRUD 权限 |
| `demo` | `demo123` | 普通用户 USER | 浏览、检索、点赞；无法进入后台 |

账号由后端启动时自动写入（密码 BCrypt 加密）；也可以在前台自行注册普通用户。

---

## 3. 已完成功能

**前台**
- 视频列表与分页，支持关键词（标题/简介/标签）、分类、难度、关卡/Boss 组合检索
- 热门推荐（Redis 缓存，10 分钟过期）
- 视频详情页：B 站 iframe 嵌入播放 / mp4 直链播放、标签、时长、播放量、点赞
- 同类视频推荐
- 登录、注册、退出登录（JWT + Redis 黑名单）
- 点赞（需登录）

**后台（仅 ADMIN）**
- 数据概览：视频数 / 分类数 / 用户数
- 视频管理：新增、编辑、删除、上下架状态、按标题/关卡与分类筛选
- 分类管理：新增、编辑、删除、排序
- 用户管理：列表、删除普通用户（管理员账号受保护）

**基础设施**
- MySQL 建表脚本 + 5 个分类 + 12 条示例视频数据
- Redis 缓存分类与热门视频，Redis 不可用时自动降级查库
- Docker Compose 一键编排 MySQL / Redis / 后端 / 前端

---

## 4. 启动方式一：Docker（推荐，无需本地安装 MySQL/Redis/JDK/Maven/Node）

在项目根目录 `ninja-video-hub` 下执行：

```bash
docker compose up -d --build
```

首次执行会拉取镜像并在容器内下载 Maven / npm 依赖，耗时较长。查看状态：

```bash
docker compose ps
docker compose logs -f backend
```

访问：

- 前台：<http://localhost>
- 后端接口：<http://localhost:8080/api/videos>
- 后台：<http://localhost/admin/dashboard>（用 admin 账号登录）

停止与清理：

```bash
docker compose down          # 停止并删除容器，保留数据库数据卷
docker compose down -v       # 连同数据库数据一起删除（恢复初始示例数据）
```

---

## 5. 启动方式二：本地开发调试

> **本机环境已安装（2026-11-26）**：
> - MySQL 8.0.42：`D:\DevTools\mysql`，Windows 服务名 `MySQL80`，root 密码 `root123456`，端口 3306
> - Redis 5.0.14：`D:\DevTools\redis`，Windows 服务名 `redis`，端口 6379，已开启 AOF
> - 两者均已注册为 Windows 服务并开机自启；`mysql`、`redis-cli` 命令已加入用户 PATH（新开的终端生效）
> - 数据库 `ninja_video_hub` 与示例数据已导入完毕，无需重复执行下方第 ① 步（重置数据时再执行即可）
>
> 服务管理：任务管理器 → 服务，或命令行 `net stop/start MySQL80`、`net stop/start redis`。

前置条件：本机已安装 MySQL 8、Redis、JDK 21（或更高，当前为 JDK 25）、Node 18+（当前为 Node 22）。

**① 初始化数据库**

```bash
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS ninja_video_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -uroot -p ninja_video_hub < sql/init.sql
```

默认连接配置为 `root / root123456`。如你的密码不同，用环境变量覆盖即可，见下方环境变量表。

**② 启动后端**

```bash
cd backend
./mvnw spring-boot:run          # Windows CMD 用 mvnw.cmd
# 或运行已构建好的包：
java -jar target/ninja-video-hub-backend-1.0.0.jar
```

后端默认监听 `8080`。

**③ 启动前端**

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。Vite 已配置 `/api` 代理到 `http://localhost:8080`。

**环境变量（覆盖默认配置）**

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/ninja_video_hub?...` | MySQL 连接串 |
| `DB_USER` | `root` | 数据库账号 |
| `DB_PASSWORD` | `root123456` | 数据库密码 |
| `REDIS_HOST` | `localhost` | Redis 地址 |
| `REDIS_PORT` | `6379` | Redis 端口 |
| `REDIS_PASSWORD` | 空 | Redis 密码 |
| `JWT_SECRET` | 内置演示密钥 | 生产环境务必更换 |
| `SERVER_PORT` | `8080` | 后端端口 |

---

## 6. 主要接口

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 公开 | 登录 |
| POST | `/api/auth/register` | 公开 | 注册 |
| POST | `/api/auth/logout` | 登录 | 退出（JWT 加入 Redis 黑名单） |
| GET | `/api/categories` | 公开 | 分类列表 |
| GET | `/api/videos` | 公开 | 分页检索（keyword / categoryId / difficulty / bossName / pageNum / pageSize） |
| GET | `/api/videos/hot` | 公开 | 热门视频（Redis 缓存） |
| GET | `/api/videos/{id}` | 公开 | 视频详情，同时播放量 +1 |
| POST | `/api/videos/{id}/like` | 登录 | 点赞 +1 |
| GET | `/api/admin/*` | ADMIN | 后台列表、统计 |
| POST/PUT/DELETE | `/api/admin/videos`、`/api/admin/categories`、`/api/admin/users` | ADMIN | 增删改 |

统一响应格式：`{ "code": 200, "message": "success", "data": ... }`。

---

## 7. 目录结构

```
ninja-video-hub/
├── backend/                  # Spring Boot 后端源码 + pom.xml + mvnw
│   └── target/*.jar          # 已构建的可运行 jar
├── frontend/                 # Vue3 源码 + vite.config.js
│   ├── dist/                 # 已构建的静态文件
│   └── node_modules/         # 已安装的前端依赖
├── sql/init.sql              # MySQL 建表 + 初始数据
├── docker/
│   ├── backend/Dockerfile
│   ├── frontend/Dockerfile
│   └── nginx/nginx.conf
├── docker-compose.yml
├── .tools/                   # 本地验证用：Maven、Maven 依赖仓库、npm 缓存（可删除）
└── README.md
```

---

## 8. 修改与上线提示

- 示例视频的 B 站 BV 号是**占位数据**，在后台「视频管理」中改成你自己的真实 `player.html?bvid=...` 地址或 mp4 直链即可。
- 视频封面留空时前台会用分类色块 + emoji 占位；填入 `cover_url` 后可替换为真实封面（当前卡片样式使用占位块，如需展示封面可在 `Home.vue` 中调整）。
- 上线阿里云前请修改：数据库/Redis 密码、`JWT_SECRET`、关闭接口跨域通配符、为上传与播放地址配置 HTTPS。
- Demo 为教学试验用途，未加入视频上传、审核、评论、支付等功能，可在现有结构上扩展。
