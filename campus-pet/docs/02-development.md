# 系统设计与开发文档

## 1. 技术架构

前端：

- Vue 3
- Vite
- 原生 CSS 响应式布局
- `fetch` 调用后端 REST API
- 后端不可用时自动切换为内置演示数据

后端：

- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 演示数据库
- MySQL 生产/课程部署数据库

数据库：

- 默认实体由 JPA 自动生成表。
- MySQL 建表与种子数据见 `database/schema.sql`。

## 2. 后端分层

- `domain`：实体与枚举，包括用户、宠物、寄养、领养、知识文章和审核日志。
- `repository`：JPA 数据访问层。
- `api`：REST 控制器，统一返回 `ApiResponse`。
- `config`：跨域配置与演示数据初始化。

## 3. API 设计

用户接口：

- `POST /api/user/register`：学生注册。
- `POST /api/user/login`：用户登录。

宠物接口：

- `GET /api/pets`：查看宠物档案，可按 `ownerId` 筛选。
- `POST /api/pets`：提交宠物档案，默认待审核。

寄养接口：

- `GET /api/foster/requests`：查看寄养需求。
- `POST /api/foster/requests`：发布寄养需求。
- `POST /api/foster/requests/{id}/applications`：申请寄养。
- `GET /api/foster/requests/{id}/applications`：查看某条需求的申请记录。

领养接口：

- `GET /api/adoption`：查看领养/流浪动物信息。
- `POST /api/adoption`：发布领养/流浪动物信息。

知识库接口：

- `GET /api/articles`：文章列表，可按 `keyword` 搜索标题或分类。
- `GET /api/articles/{id}`：文章详情。

后台接口：

- `GET /api/admin/stats`：统计数据。
- `GET /api/admin/users`：用户列表。
- `GET /api/admin/pets/pending`：待审核宠物。
- `PATCH /api/admin/pets/{id}/status`：更新宠物审核状态。
- `PATCH /api/admin/foster/{id}/status`：更新寄养需求状态。
- `PATCH /api/admin/adoption/{id}/status`：更新领养信息状态。
- `POST /api/admin/articles`：发布知识文章。
- `GET /api/admin/audit-logs`：审核日志。

## 4. 数据库设计

核心表：

- `app_user`：避免使用 MySQL 保留字 `user`，存储账号、角色和联系方式。
- `pet`：宠物档案，包含疫苗状态与审核状态。
- `foster_request`：寄养需求，包含时间、地点、照护要求和状态。
- `foster_application`：寄养申请。
- `adoption_post`：流浪动物/领养信息。
- `knowledge_article`：知识库文章。
- `audit_log`：后台审核操作记录。

## 5. 权限设计

第一版以演示为主，不引入 JWT 和 Spring Security，前端通过角色切换展示学生端和管理端。真实上线时应增加：

- 密码加密存储。
- JWT 或 Session 鉴权。
- 后端角色拦截。
- 管理员敏感操作二次确认。

## 6. 部署说明

前端：

```powershell
cd campus-pet/frontend
npm.cmd install
npm.cmd run dev
```

后端：

```powershell
cd campus-pet/backend
mvn spring-boot:run
```

MySQL 模式：

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

部署前需要在 `application.yml` 中修改 MySQL 用户名和密码。
