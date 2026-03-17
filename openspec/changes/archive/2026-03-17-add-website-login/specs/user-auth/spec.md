## ADDED Requirements

### Requirement: User registration
系统 SHALL 允许用户通过提供用户名、邮箱和密码进行注册。用户名和邮箱 MUST 唯一。密码 MUST 至少 8 个字符，包含大写字母、小写字母和数字。

#### Scenario: Successful registration
- **WHEN** 用户提交有效的用户名、邮箱和密码
- **THEN** 系统创建新用户账户，密码以 bcrypt 哈希存储，返回成功响应并自动登录

#### Scenario: Duplicate username
- **WHEN** 用户提交的用户名已存在
- **THEN** 系统返回错误提示"用户名已被使用"

#### Scenario: Weak password
- **WHEN** 用户提交的密码不满足强度要求
- **THEN** 系统返回错误提示具体的密码要求

### Requirement: User login with credentials
系统 SHALL 允许已注册用户通过用户名/邮箱和密码登录。

#### Scenario: Successful login
- **WHEN** 用户提交正确的用户名/邮箱和密码
- **THEN** 系统返回 JWT Access Token（HttpOnly Cookie）和 Refresh Token，用户进入已登录状态

#### Scenario: Invalid credentials
- **WHEN** 用户提交错误的用户名或密码
- **THEN** 系统返回"用户名或密码错误"，不区分具体哪个字段错误

#### Scenario: Rate limiting on failed attempts
- **WHEN** 同一 IP 在 15 分钟内登录失败超过 5 次
- **THEN** 系统临时锁定该 IP 的登录请求 15 分钟

### Requirement: User logout
系统 SHALL 允许已登录用户登出。

#### Scenario: Successful logout
- **WHEN** 已登录用户请求登出
- **THEN** 系统清除 Access Token 和 Refresh Token Cookie，用户进入未登录状态

### Requirement: Token refresh
系统 SHALL 支持使用 Refresh Token 获取新的 Access Token。

#### Scenario: Successful token refresh
- **WHEN** Access Token 过期但 Refresh Token 有效
- **THEN** 系统签发新的 Access Token 并更新 Cookie

#### Scenario: Expired refresh token
- **WHEN** Refresh Token 也已过期
- **THEN** 系统返回 401 未授权，用户需重新登录
