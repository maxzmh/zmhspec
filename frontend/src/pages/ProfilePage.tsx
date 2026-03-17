import React, { useState } from 'react';
import { Card, Descriptions, Tag, Button, Space, message, Input, Form, Modal, Avatar } from 'antd';
import { GoogleOutlined, GithubOutlined, UserOutlined, EditOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { authApi } from '../services/api';
import AppLayout from '../components/AppLayout';

const ProfilePage: React.FC = () => {
  const { user, refreshUser } = useAuth();
  const navigate = useNavigate();
  const [editingProfile, setEditingProfile] = useState(false);
  const [profileForm] = Form.useForm();
  const [passwordForm] = Form.useForm();
  const [setPasswordForm] = Form.useForm();
  const [showPasswordModal, setShowPasswordModal] = useState(false);
  const [showSetPasswordModal, setShowSetPasswordModal] = useState(false);

  if (!user) {
    navigate('/login');
    return null;
  }

  const handleUpdateProfile = async (values: { nickname: string; avatarUrl: string }) => {
    try {
      await authApi.updateProfile(values);
      await refreshUser();
      message.success('个人信息更新成功');
      setEditingProfile(false);
    } catch (err: any) {
      message.error(err.response?.data?.message || '更新失败');
    }
  };

  const handleChangePassword = async (values: { oldPassword: string; newPassword: string }) => {
    try {
      await authApi.changePassword(values);
      message.success('密码修改成功');
      setShowPasswordModal(false);
      passwordForm.resetFields();
    } catch (err: any) {
      message.error(err.response?.data?.message || '修改失败');
    }
  };

  const handleSetPassword = async (values: { password: string }) => {
    try {
      await authApi.setPassword(values.password);
      await refreshUser();
      message.success('密码设置成功');
      setShowSetPasswordModal(false);
      setPasswordForm.resetFields();
    } catch (err: any) {
      message.error(err.response?.data?.message || '设置失败');
    }
  };

  const handleUnlinkOAuth = (provider: string) => {
    Modal.confirm({
      title: `确认解绑 ${provider}？`,
      icon: <ExclamationCircleOutlined />,
      content: '解绑后将无法使用该账号登录',
      onOk: async () => {
        try {
          await authApi.unlinkOAuth(provider);
          await refreshUser();
          message.success('解绑成功');
        } catch (err: any) {
          message.error(err.response?.data?.message || '解绑失败');
        }
      },
    });
  };

  const handleLinkOAuth = (provider: string) => {
    window.location.href = `http://localhost:8080/auth/oauth/${provider}`;
  };

  const handleDeactivate = () => {
    Modal.confirm({
      title: '确认注销账号？',
      icon: <ExclamationCircleOutlined />,
      content: '注销后您的用户名和邮箱将被释放，但数据会保留。您可以通过登录来恢复账号。',
      okText: '确认注销',
      okType: 'danger',
      onOk: async () => {
        try {
          await authApi.deactivateAccount();
          message.success('账号已注销');
          navigate('/login');
        } catch (err: any) {
          message.error(err.response?.data?.message || '注销失败');
        }
      },
    });
  };

  const isLinked = (provider: string) =>
    user.oauthAccounts?.some((a) => a.provider === provider);

  return (
    <AppLayout>
      <div style={{ maxWidth: 600, margin: '0 auto' }}>
        {/* 个人信息 */}
        <Card
          title="个人信息"
          extra={
            !editingProfile && (
              <Button icon={<EditOutlined />} onClick={() => {
                profileForm.setFieldsValue({ nickname: user.nickname || '', avatarUrl: user.avatarUrl || '' });
                setEditingProfile(true);
              }}>编辑</Button>
            )
          }
          style={{ marginBottom: 16 }}
        >
          {editingProfile ? (
            <Form form={profileForm} onFinish={handleUpdateProfile} layout="vertical">
              <Form.Item name="nickname" label="昵称">
                <Input placeholder="设置昵称" maxLength={50} />
              </Form.Item>
              <Form.Item name="avatarUrl" label="头像 URL">
                <Input placeholder="输入头像图片链接" />
              </Form.Item>
              <Space>
                <Button type="primary" htmlType="submit">保存</Button>
                <Button onClick={() => setEditingProfile(false)}>取消</Button>
              </Space>
            </Form>
          ) : (
            <Descriptions column={1} bordered>
              <Descriptions.Item label="头像">
                <Avatar src={user.avatarUrl} icon={<UserOutlined />} size={48} />
              </Descriptions.Item>
              <Descriptions.Item label="用户名">{user.username}</Descriptions.Item>
              <Descriptions.Item label="昵称">{user.nickname || '未设置'}</Descriptions.Item>
              <Descriptions.Item label="邮箱">{user.email}</Descriptions.Item>
              <Descriptions.Item label="注册时间">
                {new Date(user.createdAt).toLocaleString('zh-CN')}
              </Descriptions.Item>
            </Descriptions>
          )}
        </Card>

        {/* 安全设置 */}
        <Card title="安全设置" style={{ marginBottom: 16 }}>
          <Space direction="vertical" style={{ width: '100%' }}>
            {user.hasPassword ? (
              <Button onClick={() => setShowPasswordModal(true)}>修改密码</Button>
            ) : (
              <Button type="primary" onClick={() => setShowSetPasswordModal(true)}>
                设置密码（当前仅使用 OAuth 登录）
              </Button>
            )}
          </Space>
        </Card>

        {/* OAuth 关联 */}
        <Card title="关联账号" style={{ marginBottom: 16 }}>
          <Space direction="vertical" style={{ width: '100%' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Space>
                <GoogleOutlined />
                <span>Google</span>
              </Space>
              {isLinked('google') ? (
                <Space>
                  <Tag color="success">已关联</Tag>
                  <Button size="small" danger onClick={() => handleUnlinkOAuth('google')}>解绑</Button>
                </Space>
              ) : (
                <Button size="small" onClick={() => handleLinkOAuth('google')}>关联</Button>
              )}
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <Space>
                <GithubOutlined />
                <span>GitHub</span>
              </Space>
              {isLinked('github') ? (
                <Space>
                  <Tag color="success">已关联</Tag>
                  <Button size="small" danger onClick={() => handleUnlinkOAuth('github')}>解绑</Button>
                </Space>
              ) : (
                <Button size="small" onClick={() => handleLinkOAuth('github')}>关联</Button>
              )}
            </div>
          </Space>
        </Card>

        {/* 危险操作 */}
        <Card title="危险操作">
          <Button danger type="primary" onClick={handleDeactivate}>注销账号</Button>
        </Card>

        {/* 修改密码弹窗 */}
        <Modal
          title="修改密码"
          open={showPasswordModal}
          onCancel={() => { setShowPasswordModal(false); passwordForm.resetFields(); }}
          footer={null}
        >
          <Form form={passwordForm} onFinish={handleChangePassword} layout="vertical">
            <Form.Item name="oldPassword" label="旧密码" rules={[{ required: true, message: '请输入旧密码' }]}>
              <Input.Password />
            </Form.Item>
            <Form.Item name="newPassword" label="新密码" rules={[
              { required: true, message: '请输入新密码' },
              { min: 8, message: '密码至少8个字符' },
              { pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/, message: '需包含大小写字母和数字' },
            ]}>
              <Input.Password />
            </Form.Item>
            <Button type="primary" htmlType="submit" block>确认修改</Button>
          </Form>
        </Modal>

        {/* 设置密码弹窗 */}
        <Modal
          title="设置密码"
          open={showSetPasswordModal}
          onCancel={() => { setShowSetPasswordModal(false); setPasswordForm.resetFields(); }}
          footer={null}
        >
          <Form form={setPasswordForm} onFinish={handleSetPassword} layout="vertical">
            <Form.Item name="password" label="密码" rules={[
              { required: true, message: '请输入密码' },
              { min: 8, message: '密码至少8个字符' },
              { pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/, message: '需包含大小写字母和数字' },
            ]}>
              <Input.Password />
            </Form.Item>
            <Button type="primary" htmlType="submit" block>设置密码</Button>
          </Form>
        </Modal>
      </div>
    </AppLayout>
  );
};

export default ProfilePage;
