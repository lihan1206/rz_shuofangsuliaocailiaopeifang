# 塑料材料配方设计与分析系统

## 技术栈
- Frontend: Bootstrap 5 + 原生 JavaScript
- Backend: Spring Boot 3 + Spring Security + Spring Data JPA
- Database: MySQL 8.0
- Deployment: Docker + Docker Compose

## 启动指南
1. 确保 Docker Desktop 已启动。
2. 在项目根目录执行：
   ```bash
   docker compose up --build
   ```
3. 等待 `mysql`、`backend`、`frontend` 容器全部启动完成。

## 服务地址
- 前端页面: http://localhost:3000
- 后端接口: http://localhost:8080
- MySQL: localhost:3307

## 测试账号
- 管理员: `admin / 123456`
- 普通用户: `user / 123456`

## 核心功能
- 原材料管理
- 配方设计与编辑
- 配方分析与结果查看
- 配方保存、查询与删除确认弹窗
- 用户登录与角色区分

## 说明
- 系统已使用 Docker Compose 完整编排前端、后端与数据库。
- 所有页面文案均为中文。
- 删除操作使用独立的 UI 确认弹窗，不使用浏览器默认提示。
