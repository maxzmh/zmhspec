import React, { useState } from 'react';
import { Form, Input, Button, Card, Divider, message, Space, Alert, Modal } from 'antd';
import { UserOutlined, LockOutlined, GoogleOutlined, GithubOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { authApi } from '../services/api';

const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [recoverInfo, setRecoverInfo] = useState<{ email: string; password: string } | null>(null);
  const [recoverLoading, setRecoverLoading] = useState(false);
  const [newUsername, setNewUsername] = useState('');
  const [usernameConflict, setUsernameConflict] = useState(false);

  const onFinish = async (values: { usernameOrEmail: string; password: string }) => {
    setLoading(true);
    try {
      await login(values.usernameOrEmail, values.password);
      message.success('登录成功');
      navigate('/');
    } catch (err: any) {
      if (err.response?.status === 410) {
        // Account is soft-deleted, offer recovery
        setRecoverInfo({ email: values.usernameOrEmail, password: values.password });
      } else {
        message.error(err.response?.data?.message || '登录失败');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleRecover = async () => {
    if (!recoverInfo) return;
    setRecoverLoading(true);
    try {
      await authApi.recoverAccount({
        email: recoverInfo.email,
        password: recoverInfo.password,
        newUsername: usernameConflict && newUsername ? newUsername : undefined,
      });
      message.success('账号恢复成功，已自动登录');
      setRecoverInfo(null);
      setUsernameConflict(false);
      setNewUsername('');
      navigate('/');
    } catch (err: any) {
      const msg = err.response?.data?.message || '恢复失败';
      if (msg.includes('用户名') && msg.includes('已被占用')) {
        setUsernameConflict(true);
        message.warning('原用户名已被占用，请输入新用户名');
      } else {
        message.error(msg);
      }
    } finally {
      setRecoverLoading(false);
    }
  };

  const handleCancelRecover = () => {
    setRecoverInfo(null);
    setUsernameConflict(false);
    setNewUsername('');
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

      {/* 账号恢复弹窗 */}
      <Modal
        title="账号恢复"
        open={!!recoverInfo}
        onCancel={handleCancelRecover}
        footer={null}
      >
        <Alert
          message="该账号已注销"
          description="您的账号已注销但数据仍保留，是否恢复账号？"
          type="warning"
          showIcon
          style={{ marginBottom: 16 }}
        />
        {usernameConflict && (
          <div style={{ marginBottom: 16 }}>
            <p>原用户名已被其他用户占用，请输入新用户名：</p>
            <Input
              placeholder="新用户名"
              value={newUsername}
              onChange={(e) => setNewUsername(e.target.value)}
            />
          </div>
        )}
        <Space>
          <Button
            type="primary"
            loading={recoverLoading}
            onClick={handleRecover}
            disabled={usernameConflict && !newUsername}
          >
            恢复账号
          </Button>
          <Button onClick={handleCancelRecover}>取消</Button>
        </Space>
      </Modal>
    </div>
  );
};

export default LoginPage;
