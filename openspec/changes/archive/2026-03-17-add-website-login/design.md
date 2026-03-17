## Context

当前项目是一个新建网站，尚无用户认证系统。需要从零构建完整的登录体系，同时支持传统用户名密码登录和 OAuth 社交登录（Google、GitHub）。

## Goals / Non-Goals

**Goals:**
- 提供安全可靠的用户注册和登录功能
- 支持 Google 和 GitHub OAuth 社交登录
- 实现基于 JWT 的无状态会话管理
- 确保密码安全存储（bcrypt 哈希）
- 提供密码重置流程

**Non-Goals:**
- 不实现多因素认证（MFA）——后续迭代考虑
- 不实现角色权限系统（RBAC）——当前仅需登录/未登录两种状态
- 不实现手机号验证码登录
- 不实现 SSO 企业登录

## Decisions

### 1. 认证方案：JWT（Access Token + Refresh Token）

**选择**: 使用短期 Access Token（15分钟）+ 长期 Refresh Token（7天）的双 token 方案。

**理由**: 无状态认证，便于水平扩展；Refresh Token 机制平衡了安全性和用户体验。

**备选方案**:
- Session-based 认证：需要服务端存储，扩展性差
- 单 Token 方案：要么过期太快影响体验，要么过期太慢影响安全

### 2. 密码存储：bcrypt

**选择**: 使用 bcrypt 进行密码哈希，cost factor 设为 12。

**理由**: 业界成熟方案，自带 salt，抗暴力破解。

**备选方案**:
- Argon2：更新更强，但生态支持不如 bcrypt 广泛
- SHA-256 + salt：不够安全，不建议用于密码哈希

### 3. OAuth 集成：Authorization Code Flow

**选择**: 使用 OAuth 2.0 Authorization Code Flow。

**理由**: 最安全的 OAuth 流程，适合有后端的 Web 应用。Token 不暴露在前端。

### 4. 数据模型：用户表与 OAuth 账号分离

**选择**: users 表存储核心用户信息，oauth_accounts 表存储第三方登录关联。

**理由**: 一个用户可以关联多个 OAuth 提供商；本地注册用户后续也可绑定 OAuth 账号。

### 5. Token 存储：HttpOnly Cookie

**选择**: Access Token 存储在 HttpOnly Cookie 中。

**理由**: 防止 XSS 攻击窃取 token，比 localStorage 更安全。

## Risks / Trade-offs

- **[JWT 无法即时撤销]** → 使用短期 Access Token（15分钟）减少影响窗口；关键操作可增加 token 黑名单机制
- **[OAuth 提供商服务中断]** → 用户仍可使用用户名密码登录；UI 展示友好的降级提示
- **[密码重置邮件被滥用]** → 实施速率限制，同一邮箱每小时最多 3 次重置请求
- **[CSRF 攻击]** → Cookie 设置 SameSite=Strict，OAuth 流程使用 state 参数防护
