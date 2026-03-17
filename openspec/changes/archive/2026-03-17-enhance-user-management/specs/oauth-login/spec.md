## ADDED Requirements

### Requirement: OAuth account unlinking
系统 SHALL 允许已登录用户解绑已关联的 OAuth 账号。

#### Scenario: Successful OAuth unlink
- **WHEN** 已登录用户请求解绑某个 OAuth 账号且用户已设置密码或仍有其他 OAuth 账号
- **THEN** 系统删除该 OAuth 关联记录并返回成功响应

#### Scenario: Unlink without password and single OAuth
- **WHEN** 已登录用户请求解绑唯一的 OAuth 账号且用户未设置密码
- **THEN** 系统返回"请先设置密码再解绑，否则将无法登录"

#### Scenario: Unlink last login method
- **WHEN** 已登录用户请求解绑 OAuth 账号且解绑后将没有任何登录方式
- **THEN** 系统拒绝解绑并提示至少保留一种登录方式
