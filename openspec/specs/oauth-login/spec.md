## ADDED Requirements

### Requirement: OAuth login initiation
系统 SHALL 支持通过 Google 和 GitHub 发起 OAuth 登录流程。

#### Scenario: Initiate Google login
- **WHEN** 用户点击"使用 Google 登录"按钮
- **THEN** 系统重定向到 Google OAuth 授权页面，携带正确的 client_id、redirect_uri 和 state 参数

#### Scenario: Initiate GitHub login
- **WHEN** 用户点击"使用 GitHub 登录"按钮
- **THEN** 系统重定向到 GitHub OAuth 授权页面，携带正确的 client_id、redirect_uri 和 state 参数

### Requirement: OAuth callback handling
系统 SHALL 正确处理 OAuth 回调，完成用户认证。

#### Scenario: First-time OAuth login
- **WHEN** OAuth 回调返回授权码且该 OAuth 账号首次登录
- **THEN** 系统创建新用户，关联 OAuth 账号，签发 JWT Token，用户进入已登录状态

#### Scenario: Returning OAuth login
- **WHEN** OAuth 回调返回授权码且该 OAuth 账号已关联现有用户
- **THEN** 系统直接签发 JWT Token，用户进入已登录状态

#### Scenario: OAuth state mismatch
- **WHEN** OAuth 回调的 state 参数与发起时不匹配
- **THEN** 系统拒绝认证并返回 CSRF 错误提示

#### Scenario: OAuth provider error
- **WHEN** OAuth 提供商返回错误（用户拒绝授权或服务异常）
- **THEN** 系统重定向到登录页面并展示友好的错误提示

### Requirement: OAuth account linking
系统 SHALL 允许已注册用户将 OAuth 账号关联到现有账户。

#### Scenario: Link OAuth to existing account
- **WHEN** 已登录用户发起 OAuth 关联流程
- **THEN** 系统将 OAuth 账号关联到当前用户，后续可使用该 OAuth 账号直接登录

#### Scenario: OAuth email conflict
- **WHEN** OAuth 返回的邮箱已被其他账户使用
- **THEN** 系统提示邮箱已关联其他账户，建议用户使用该账户登录后进行关联
