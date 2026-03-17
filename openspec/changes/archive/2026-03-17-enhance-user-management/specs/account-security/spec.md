## ADDED Requirements

### Requirement: Change password
系统 SHALL 允许已设置密码的用户在已登录状态下修改密码。

#### Scenario: Successful password change
- **WHEN** 已登录用户提交正确的旧密码和符合要求的新密码
- **THEN** 系统更新密码哈希并返回成功响应

#### Scenario: Wrong old password
- **WHEN** 已登录用户提交的旧密码不正确
- **THEN** 系统返回"旧密码错误"

#### Scenario: Weak new password
- **WHEN** 已登录用户提交的新密码不满足强度要求（至少8位，包含大小写字母和数字）
- **THEN** 系统返回具体的密码要求提示

### Requirement: Set password for OAuth users
系统 SHALL 允许纯 OAuth 用户（未设置密码）首次设置密码。

#### Scenario: Successful password setup
- **WHEN** 无密码的已登录用户提交符合要求的新密码
- **THEN** 系统设置密码哈希，用户后续可使用用户名密码登录

#### Scenario: Already has password
- **WHEN** 已有密码的用户尝试使用设置密码接口
- **THEN** 系统返回"已有密码，请使用修改密码功能"
