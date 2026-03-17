## Why

当前网站缺少用户认证功能，用户无法注册、登录或管理个人账户。添加登录功能是实现个性化体验、数据安全和用户管理的基础。

## What Changes

- 新增用户注册和登录页面（支持用户名+密码方式）
- 新增 OAuth 社交登录（支持 Google、GitHub 第三方登录）
- 新增用户会话管理（JWT token 认证）
- 新增用户数据模型和数据库表
- 新增密码重置功能
- 新增登录/注册 API 端点

## Capabilities

### New Capabilities
- `user-auth`: 用户注册、登录、登出的核心认证流程，包括用户名密码认证和 JWT 会话管理
- `oauth-login`: 第三方 OAuth 社交登录集成（Google、GitHub），包括回调处理和账号关联
- `user-management`: 用户数据模型、密码重置、个人信息管理

### Modified Capabilities

（无现有 capability 需要修改）

## Impact

- **数据库**: 新增 users 表、oauth_accounts 表、sessions 表
- **API**: 新增 /auth/* 系列端点（register、login、logout、refresh、oauth callback）
- **前端**: 新增登录/注册页面组件、认证状态管理
- **依赖**: 需要引入 JWT 库、OAuth 客户端库、密码哈希库（bcrypt）
- **安全**: 需要实现 CSRF 防护、速率限制、密码强度校验
