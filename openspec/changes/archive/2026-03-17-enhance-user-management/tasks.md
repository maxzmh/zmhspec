## 1. 数据模型扩展

- [x] 1.1 User 实体新增 nickname、avatar_url、status、deleted_at 字段
- [x] 1.2 UserInfoResponse DTO 新增 nickname、avatarUrl、hasPassword 字段

## 2. 个人信息编辑 API

- [x] 2.1 实现 PUT /auth/profile 端点（更新 nickname 和 avatar_url，URL 格式校验）
- [x] 2.2 前端 ProfilePage 添加昵称和头像 URL 编辑表单

## 3. 密码管理

- [x] 3.1 实现 PUT /auth/password 修改密码端点（验证旧密码、校验新密码强度）
- [x] 3.2 实现 POST /auth/password/set 设置密码端点（仅限无密码的 OAuth 用户）
- [x] 3.3 前端 ProfilePage 添加安全设置区域（修改密码 / 设置密码表单，根据 hasPassword 切换）

## 4. OAuth 解绑

- [x] 4.1 实现 DELETE /auth/oauth/{provider} 解绑端点（检查剩余登录方式、无密码时拒绝解绑）
- [x] 4.2 前端 ProfilePage OAuth 区域添加解绑按钮和确认提示

## 5. 账号注销与恢复

- [x] 5.1 实现 DELETE /auth/account 注销端点（软删除、释放 username/email、清除 Cookie）
- [x] 5.2 修改登录逻辑：检测软删除用户，返回特定状态码提示可恢复
- [x] 5.3 实现 POST /auth/account/recover 恢复端点（检查 username/email 冲突、还原用户状态）
- [x] 5.4 前端 ProfilePage 添加注销账号按钮和二次确认弹窗
- [x] 5.5 前端登录页处理软删除用户恢复流程（展示恢复提示、处理用户名冲突）

## 6. 注册逻辑调整

- [x] 6.1 修改注册和唯一性校验逻辑，排除 status=deleted 的用户占用的 username/email
