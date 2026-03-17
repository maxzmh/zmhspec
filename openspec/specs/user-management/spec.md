## ADDED Requirements

### Requirement: User data model
系统 SHALL 维护用户数据模型，包含用户基本信息、认证信息和账号状态。

#### Scenario: User record structure
- **WHEN** 新用户注册（本地或 OAuth）
- **THEN** 系统创建包含 id、username、email、password_hash（本地注册）、nickname（可选）、avatar_url（可选）、status（默认 active）、deleted_at（可选）、created_at、updated_at 字段的用户记录

#### Scenario: OAuth account record structure
- **WHEN** 用户通过 OAuth 登录或关联 OAuth 账号
- **THEN** 系统创建包含 id、user_id、provider、provider_user_id、access_token、created_at 字段的 OAuth 账号记录

### Requirement: Password reset
系统 SHALL 允许用户通过邮箱重置密码。

#### Scenario: Request password reset
- **WHEN** 用户提交已注册的邮箱请求密码重置
- **THEN** 系统发送包含重置链接的邮件，链接包含一次性 token（有效期 1 小时）

#### Scenario: Reset with valid token
- **WHEN** 用户使用有效的重置 token 提交新密码
- **THEN** 系统更新密码哈希，使所有现有会话失效，用户可使用新密码登录

#### Scenario: Reset with expired token
- **WHEN** 用户使用过期的重置 token
- **THEN** 系统返回"重置链接已过期，请重新申请"

#### Scenario: Rate limit reset requests
- **WHEN** 同一邮箱在 1 小时内请求超过 3 次密码重置
- **THEN** 系统拒绝请求并提示稍后再试

### Requirement: User profile view
系统 SHALL 允许已登录用户查看自己的基本信息。

#### Scenario: View profile
- **WHEN** 已登录用户访问个人信息页面
- **THEN** 系统展示用户名、昵称、头像、邮箱、注册时间和已关联的 OAuth 账号列表
