import React from 'react';
import { Form, Input, Button, Card, Divider, message, Space } from 'antd';
import { UserOutlined, LockOutlined, GoogleOutlined, GithubOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = React.useState(false);

  const onFinish = async (values: { usernameOrEmail: string; password: string }) => {
    setLoading(true);
    try {
      await login(values.usernameOrEmail, values.password);
      message.success('登录成功');
      navigate('/');
    } catch (err: any) {
      message.error(err.response?.data?.message || '登录失败');
    } finally {
      setLoading(false);
    }
  };

  const handleOAuthLogin = (provider: string) => {
    window.location.href = `http://localhost:8080/auth/oauth/${provider}`;
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', background: '#f0f2f5' }}>
      <Card title="登录" style={{ width: 400 }}>
        <Form name="login" onFinish={onFinish} size="large">
          <Form.Item name="usernameOrEmail" rules={[{ required: true, message: '请输入用户名或邮箱' }]}>
            <Input prefix={<UserOutlined />} placeholder="用户名或邮箱" />
          </Form.Item>
          <Form.Item name="password" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="密码" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block>
              登录
            </Button>
          </Form.Item>
        </Form>

        <div style={{ textAlign: 'center', marginBottom: 16 }}>
          <Link to="/forgot-password">忘记密码？</Link>
          <span style={{ margin: '0 8px' }}>|</span>
          <Link to="/register">注册新账号</Link>
        </div>

        <Divider>第三方登录</Divider>
        <Space style={{ width: '100%', justifyContent: 'center' }}>
          <Button icon={<GoogleOutlined />} onClick={() => handleOAuthLogin('google')}>
            Google
          </Button>
          <Button icon={<GithubOutlined />} onClick={() => handleOAuthLogin('github')}>
            GitHub
          </Button>
        </Space>
      </Card>
    </div>
  );
};

export default LoginPage;
