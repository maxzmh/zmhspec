## Why

当前用户只能查看个人信息，无法编辑资料、修改密码、解绑 OAuth 或注销账号。用户缺乏对自己账号的完整控制能力，需要增强用户自我管理功能。

## What Changes

- 新增用户个人信息编辑（昵称、头像 URL）
- 新增已登录状态下修改密码功能（需验证旧密码）
- 新增纯 OAuth 用户设置密码功能
- 新增解绑 OAuth 账号功能（需至少保留一种登录方式，无密码时强制先设置密码）
- 新增账号注销功能（软删除，释放用户名和邮箱，数据永久保留）
- 新增已注销账号恢复功能（登录时检测并提示恢复）
- User 数据模型扩展：新增 nickname、avatar_url、status、deleted_at 字段

## Capabilities

### New Capabilities
- `user-profile-edit`: 用户个人信息编辑，包括修改昵称和设置头像 URL
- `account-security`: 已登录状态下修改密码、纯 OAuth 用户设置密码
- `account-lifecycle`: 账号注销（软删除）与恢复

### Modified Capabilities
- `user-management`: 用户数据模型扩展（新增 nickname、avatar_url、status、deleted_at 字段），用户信息查看接口返回新字段
- `oauth-login`: 新增解绑 OAuth 账号功能，解绑前强制设置密码的校验逻辑

## Impact

- **数据库**: users 表新增 4 个字段（nickname、avatar_url、status、deleted_at）
- **API**: 新增 PUT /auth/profile、PUT /auth/password、DELETE /auth/account、POST /auth/account/recover、DELETE /auth/oauth/{provider} 端点
- **前端**: ProfilePage 增加编辑功能、新增安全设置区域、新增注销确认流程
- **现有逻辑**: 登录流程需检测软删除用户并提示恢复；注册流程需排除软删除用户占用的用户名/邮箱
