# InternHub 实习岗位投递管理平台

面向在校学生的实习岗位投递管理后端项目，支持学生、企业、管理员三种角色：
企业发布岗位，学生上传简历并投递，企业处理投递状态，管理员管理用户与岗位。

## 技术栈

- JDK 21 + Spring Boot 3.3 + Maven
- Spring Security + JWT 无状态鉴权、BCrypt 密码加密
- MyBatis-Plus + MySQL 8（分页插件、逻辑删除）
- Spring Cache 缓存（默认本地缓存，可切换 Redis）
- SpringDoc OpenAPI 接口文档（Swagger UI）
- JUnit 5 单元测试、Docker / docker-compose 部署

## 功能一览

| 模块 | 功能 |
|---|---|
| 账号 | 注册（学生/企业）、登录发 JWT、查看当前用户 |
| 企业 | 创建/修改/查看企业资料，公开查看企业资料 |
| 岗位 | 企业发布/修改/下线自己的岗位；公开列表（关键词、方向、城市筛选，分页）；岗位详情与热门岗位走缓存；管理员可下线任意岗位 |
| 简历 | 学生上传 PDF 简历（校验类型与大小）、列表、删除、下载（本人/管理员/收到投递的企业） |
| 投递 | 学生投递（防重复）、我的投递、企业收到的投递、企业更新状态（状态机校验）、学生撤回未处理投递 |
| 管理员 | 用户列表、禁用/启用用户、下线任意岗位 |

## 项目结构

```
intern-hub
├── pom.xml
├── Dockerfile / docker-compose.yml
├── sql/init.sql                  # 建库建表 + 预置管理员
├── docs/面试讲解.md               # 项目亮点与面试问答
└── src
    ├── main/java/com/ai/internhub
    │   ├── InternHubApplication.java
    │   ├── common/       # 统一返回、分页返回、业务异常、全局异常处理
    │   ├── config/       # Security 配置、MyBatis-Plus 分页配置
    │   ├── security/     # JWT 工具、认证过滤器、当前用户
    │   ├── controller/   # 接口层
    │   ├── service/      # 业务层
    │   ├── mapper/       # 数据访问层
    │   ├── entity/       # 实体类
    │   ├── dto/          # 请求/响应对象
    │   └── enums/        # 角色、投递状态机
    ├── main/resources/application.yml
    └── test/java/com/ai/internhub   # 单元测试
```

## 快速开始（本地运行）

1. 用 IDEA 打开本项目，项目 SDK 选择 **JDK 21**（没有的话在 IDEA 里下载）
2. 在 DataGrip 中执行 `sql/init.sql` 建库建表
3. 把 `src/main/resources/application.yml` 里的数据库密码改成你自己的
   （默认 root/root，也可用环境变量 `DB_USERNAME` / `DB_PASSWORD` 覆盖）
4. 运行 `InternHubApplication`
5. 浏览器访问 http://localhost:8080/api/health ，看到 `{"code":200,...}` 说明启动成功
6. 接口文档：http://localhost:8080/swagger-ui.html

## 快速开始（Docker）

装好 Docker Desktop 后，在项目根目录执行：

```bash
docker compose up -d --build
```

会同时启动 MySQL、Redis 和应用，建表脚本自动执行，缓存自动切到 Redis。
应用地址 http://localhost:8080 ，MySQL 映射到本机 3307 端口（避免和本机 MySQL 冲突）。

## 默认账号

- 管理员：`admin` / `admin123`（init.sql 预置，**上线后务必修改密码**）
- 学生、企业账号通过注册接口创建：`POST /api/auth/register`，role 传 `STUDENT` 或 `COMPANY`

登录后把返回的 token 放到请求头：`Authorization: Bearer <token>`。

## 接口表

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /api/health | 健康检查 | 公开 |
| POST | /api/auth/register | 注册 | 公开 |
| POST | /api/auth/login | 登录，返回 JWT | 公开 |
| GET | /api/auth/me | 当前登录用户 | 登录 |
| POST | /api/company | 创建企业资料 | 企业 |
| PUT | /api/company | 修改企业资料 | 企业 |
| GET | /api/company/me | 我的企业资料 | 企业 |
| GET | /api/company/{id} | 企业资料详情 | 公开 |
| GET | /api/jobs | 岗位列表（筛选+分页） | 公开 |
| GET | /api/jobs/hot | 热门岗位（缓存） | 公开 |
| GET | /api/jobs/{id} | 岗位详情（缓存） | 公开 |
| GET | /api/jobs/mine | 我发布的岗位 | 企业 |
| POST | /api/jobs | 发布岗位 | 企业 |
| PUT | /api/jobs/{id} | 修改岗位 | 企业（自己的） |
| DELETE | /api/jobs/{id} | 下线岗位 | 企业（自己的）/管理员 |
| POST | /api/resumes | 上传简历 PDF | 学生 |
| GET | /api/resumes | 我的简历列表 | 学生 |
| DELETE | /api/resumes/{id} | 删除简历 | 学生（自己的） |
| GET | /api/resumes/{id}/download | 下载简历 | 本人/管理员/收到投递的企业 |
| POST | /api/applications | 投递岗位 | 学生 |
| GET | /api/applications/mine | 我的投递 | 学生 |
| GET | /api/applications/received | 收到的投递 | 企业 |
| PUT | /api/applications/{id}/status | 更新投递状态 | 企业 |
| DELETE | /api/applications/{id} | 撤回投递 | 学生 |
| GET | /api/admin/users | 用户列表 | 管理员 |
| PUT | /api/admin/users/{id}/status | 禁用/启用用户 | 管理员 |
| DELETE | /api/admin/jobs/{id} | 下线任意岗位 | 管理员 |

## 投递状态流转

```
APPLIED 已投递 -> VIEWED 已查看 -> INTERVIEW 面试中 -> OFFER 录用
      |                |                |
      +------> REJECTED 拒绝 <----------+
APPLIED -> WITHDRAWN 学生撤回（撤回后可重新投递同一岗位）
```

状态机定义在 `enums/ApplicationStatus.java`，非法流转（如跳过面试直接发 Offer、
终态再修改）会被业务层拦截并返回 400。

## 配置说明

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| DB_HOST / DB_PORT | localhost / 3306 | MySQL 地址 |
| DB_USERNAME / DB_PASSWORD | root / root | MySQL 账号 |
| CACHE_TYPE | simple | simple=本地缓存，redis=Redis 缓存 |
| REDIS_HOST / REDIS_PORT | localhost / 6379 | Redis 地址 |
| JWT_SECRET | 开发用默认值 | JWT 签名密钥，生产环境务必修改 |
| UPLOAD_DIR | uploads | 简历文件存放目录 |

## 运行测试

```bash
mvn test
```

覆盖投递状态机、JWT 生成/解析/防篡改、BCrypt 加密校验，不依赖数据库。
