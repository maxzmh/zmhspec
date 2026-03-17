## 1. 项目基础设置

- [x] 1.1 初始化后端项目结构，安装核心依赖（JWT 库、bcrypt、OAuth 客户端库）
- [x] 1.2 初始化前端项目结构，安装核心依赖（React、Ant Design）
- [x] 1.3 配置数据库连接和环境变量（Mysql、OAuth client_id/secret、JWT secret、数据库 URL）

## 2. 数据模型

- [x] 2.1 创建 users 表（id、username、email、password_hash、created_at、updated_at）
- [x] 2.2 创建 oauth_accounts 表（id、user_id、provider、provider_user_id、access_token、created_at）
- [x] 2.3 创建密码重置 token 表（id、user_id、token、expires_at、used）

## 3. 用户注册与登录 API

- [x] 3.1 实现 POST /auth/register 注册端点（用户名/邮箱唯一校验、密码强度校验、bcrypt 哈希）
- [x] 3.2 实现 POST /auth/login 登录端点（凭证验证、JWT 签发、HttpOnly Cookie 设置）
- [x] 3.3 实现 POST /auth/logout 登出端点（清除 Cookie）
- [x] 3.4 实现 POST /auth/refresh Token 刷新端点
- [x] 3.5 实现登录失败速率限制（同一 IP 15分钟内 5 次失败锁定）

## 4. OAuth 社交登录

- [x] 4.1 实现 GET /auth/oauth/google 发起 Google OAuth 流程（重定向到授权页面）
- [x] 4.2 实现 GET /auth/oauth/google/callback 处理 Google 回调（授权码换 token、创建/关联用户）
- [x] 4.3 实现 GET /auth/oauth/github 发起 GitHub OAuth 流程
- [x] 4.4 实现 GET /auth/oauth/github/callback 处理 GitHub 回调
- [x] 4.5 实现 OAuth state 参数 CSRF 防护
- [x] 4.6 实现 OAuth 账号关联（已登录用户绑定 OAuth 账号）

## 5. 密码重置

- [x] 5.1 实现 POST /auth/password-reset/request 发送重置邮件（生成一次性 token，1小时有效期）
- [x] 5.2 实现 POST /auth/password-reset/confirm 重置密码（验证 token、更新密码、使现有会话失效）
- [x] 5.3 实现密码重置速率限制（同一邮箱每小时最多 3 次）

## 6. 认证中间件

- [x] 6.1 实现 JWT 认证中间件（解析 Cookie 中的 token、验证签名和过期时间）
- [x] 6.2 实现受保护路由装饰器（需要登录才能访问的端点）

## 7. 用户信息 API

- [x] 7.1 实现 GET /auth/me 获取当前用户信息（用户名、邮箱、注册时间、已关联 OAuth 账号）

## 8. 前端页面

- [x] 8.1 创建登录页面（用户名/邮箱+密码表单、Google/GitHub 登录按钮）
- [x] 8.2 创建注册页面（用户名+邮箱+密码表单、密码强度提示）
- [x] 8.3 创建密码重置页面（申请重置+设置新密码）
- [x] 8.4 创建用户信息页面（展示基本信息、OAuth 账号关联管理）
- [x] 8.5 实现前端认证状态管理（登录/未登录状态切换、token 自动刷新）
