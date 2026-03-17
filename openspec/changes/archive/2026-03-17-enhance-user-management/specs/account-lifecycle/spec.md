## ADDED Requirements

### Requirement: Account deactivation
系统 SHALL 允许已登录用户注销自己的账号（软删除）。

#### Scenario: Successful account deactivation
- **WHEN** 已登录用户确认注销账号
- **THEN** 系统将用户 status 设为 deleted，记录 deleted_at，将 username 和 email 加 `deleted_{id}_` 前缀释放唯一约束，清除认证 Cookie

#### Scenario: Deactivated user login attempt
- **WHEN** 已注销用户尝试使用原邮箱登录
- **THEN** 系统提示"该账号已注销，是否恢复？"

### Requirement: Account recovery
系统 SHALL 允许已注销的用户恢复账号。

#### Scenario: Successful account recovery
- **WHEN** 已注销用户确认恢复账号且原 username 和 email 未被占用
- **THEN** 系统将 status 恢复为 active，还原 username 和 email，清除 deleted_at，用户自动登录

#### Scenario: Username conflict on recovery
- **WHEN** 已注销用户确认恢复账号但原 username 已被新用户注册
- **THEN** 系统提示用户设置新的用户名后完成恢复

#### Scenario: Email conflict on recovery
- **WHEN** 已注销用户确认恢复账号但原 email 已被新用户注册
- **THEN** 系统返回"原邮箱已被其他账号使用，无法恢复"
