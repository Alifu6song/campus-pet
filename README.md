# 智宠校园网站版

“智宠校园”是面向高校场景的校园宠物服务与管理平台 MVP。项目由原微信小程序方案调整为响应式 Web 网站，服务大创结项展示，覆盖宠物档案、寄养互助、领养/流浪动物、科学养宠知识库和管理后台。

## 项目结构

```text
campus-pet/
├─ backend/   Spring Boot REST API
├─ frontend/  Vue 3 + Vite 演示网站
├─ database/  MySQL 建表与种子数据
└─ docs/      需求、开发、测试、结项展示和未来拓展文档
```

## 快速查看前端

```powershell
cd campus-pet/frontend
npm.cmd install
npm.cmd run dev
```

前端会优先请求 `http://localhost:8080/api`，如果后端未启动，会自动使用内置演示数据，便于结项答辩演示。

如果使用本仓库内置的便携工具和启动脚本，也可以直接运行：

```powershell
powershell -ExecutionPolicy Bypass -File .\campus-pet\scripts\start-frontend.ps1
```

## 启动后端

本机安装 JDK 17 和 Maven 后：

```powershell
cd campus-pet/backend
mvn spring-boot:run
```

本仓库也支持使用 `.tools` 目录中的便携 JDK/Maven：

```powershell
powershell -ExecutionPolicy Bypass -File .\campus-pet\scripts\start-backend.ps1
```

默认使用 H2 内存数据库便于演示；如需 MySQL，创建数据库并启用 `mysql` profile：

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

MySQL 建表脚本见 [schema.sql](./campus-pet/database/schema.sql)。

## 默认演示账号

- 学生：`student01` / `123456`
- 管理员：`admin` / `admin123`

## 文档

- [项目需求规格说明书](./campus-pet/docs/01-requirements.md)
- [系统设计与开发文档](./campus-pet/docs/02-development.md)
- [测试文档](./campus-pet/docs/03-testing.md)
- [结项展示说明](./campus-pet/docs/04-final-presentation.md)
- [未来拓展方案](./campus-pet/docs/05-roadmap.md)
