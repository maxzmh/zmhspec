import React from 'react';
import { Card, Descriptions, Tag, Button, Space, message } from 'antd';
import { GoogleOutlined, GithubOutlined, LogoutOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const ProfilePage: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user) {
    navigate('/login');
    return null;
  }

  const handleLogout = async () => {
    await logout();
    message.success('已登出');
    navigate('/login');
  };

  const handleLinkOAuth = (provider: string) => {
    window.location.href = `http://localhost:8080/auth/oauth/${provider}`;
  };

  const isLinked = (provider: string) =>
    user.oauthAccounts?.some((a) => a.provider === provider);

  return (
    <div style={{ display: 'flex', justifyContent: 'center', paddingTop: 48, minHeight: '100vh', background: '#f0f2f5' }}>
      <Card title="个人信息" style={{ width: 600, height: 'fit-content' }}
            extra={<Button icon={<LogoutOutlined />} onClick={handleLogout} danger>登出</Button>}>
        <Descriptions column={1} bordered>
          <Descriptions.Item label="用户名">{user.username}</Descriptions.Item>
          <Descriptions.Item label="邮箱">{user.email}</Descriptions.Item>
          <Descriptions.Item label="注册时间">
            {new Date(user.createdAt).toLocaleString('zh-CN')}
          </Descriptions.Item>
          <Descriptions.Item label="关联账号">
            <Space>
              {isLinked('google') ? (
                <Tag icon={<GoogleOutlined />} color="success">Google 已关联</Tag>
              ) : (
                <Button size="small" icon={<GoogleOutlined />} onClick={() => handleLinkOAuth('google')}>
                  关联 Google
                </Button>
              )}
              {isLinked('github') ? (
                <Tag icon={<GithubOutlined />} color="success">GitHub 已关联</Tag>
              ) : (
                <Button size="small" icon={<GithubOutlined />} onClick={() => handleLinkOAuth('github')}>
                  关联 GitHub
                </Button>
              )}
            </Space>
          </Descriptions.Item>
        </Descriptions>
      </Card>
    </div>
  );
};

export default ProfilePage;
