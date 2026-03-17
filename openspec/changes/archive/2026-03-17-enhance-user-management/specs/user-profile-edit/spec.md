## ADDED Requirements

### Requirement: Edit nickname
系统 SHALL 允许已登录用户修改自己的昵称。

#### Scenario: Successful nickname update
- **WHEN** 已登录用户提交新的昵称（1-50个字符）
- **THEN** 系统更新用户的 nickname 字段并返回成功响应

#### Scenario: Empty nickname
- **WHEN** 已登录用户提交空的昵称
- **THEN** 系统清除 nickname 字段（回退到显示 username）

### Requirement: Set avatar URL
系统 SHALL 允许已登录用户设置头像 URL。

#### Scenario: Successful avatar URL update
- **WHEN** 已登录用户提交有效的头像 URL
- **THEN** 系统更新用户的 avatar_url 字段并返回成功响应

#### Scenario: Clear avatar
- **WHEN** 已登录用户提交空的头像 URL
- **THEN** 系统清除 avatar_url 字段（前端显示默认头像）

#### Scenario: Invalid avatar URL
- **WHEN** 已登录用户提交的 URL 格式不合法
- **THEN** 系统返回"头像链接格式不正确"错误
