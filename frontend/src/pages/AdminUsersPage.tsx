import React, { useEffect, useState, useCallback } from 'react';
import { Table, Tag, Input, Select, Button, message, Space } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { adminApi, AdminUser } from '../services/api';
import AppLayout from '../components/AppLayout';

const { Search } = Input;

const AdminUsersPage: React.FC = () => {
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [size] = useState(10);
  const [keyword, setKeyword] = useState('');
  const [loading, setLoading] = useState(false);

  const fetchUsers = useCallback(async () => {
    setLoading(true);
    try {
      const res = await adminApi.listUsers({ keyword, page, size });
      const data = res.data.data;
      setUsers(data.items);
      setTotal(data.total);
    } catch (err: any) {
      message.error(err.response?.data?.message || '获取用户列表失败');
    } finally {
      setLoading(false);
    }
  }, [keyword, page, size]);

  useEffect(() => {
    fetchUsers();
  }, [fetchUsers]);

  const handleRoleChange = async (id: number, role: string) => {
    try {
      await adminApi.updateRole(id, role);
      message.success('角色更新成功');
      fetchUsers();
    } catch (err: any) {
      message.error(err.response?.data?.message || '更新失败');
    }
  };

  const handleStatusToggle = async (record: AdminUser) => {
    const newStatus = record.status === 'active' ? 'disabled' : 'active';
    try {
      await adminApi.updateStatus(record.id, newStatus);
      message.success('状态更新成功');
      fetchUsers();
    } catch (err: any) {
      message.error(err.response?.data?.message || '更新失败');
    }
  };

  const columns: ColumnsType<AdminUser> = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: '用户名', dataIndex: 'username' },
    { title: '邮箱', dataIndex: 'email' },
    { title: '昵称', dataIndex: 'nickname', render: (v) => v || '-' },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: string) => (
        <Tag color={status === 'active' ? 'green' : 'red'}>
          {status === 'active' ? '正常' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '角色',
      dataIndex: 'role',
      width: 100,
      render: (role: string) => (
        <Tag color={role === 'admin' ? 'blue' : 'default'}>
          {role === 'admin' ? '管理员' : '用户'}
        </Tag>
      ),
    },
    {
      title: '注册时间',
      dataIndex: 'createdAt',
      width: 170,
      render: (v: string) => v ? new Date(v).toLocaleString('zh-CN') : '-',
    },
    {
      title: '操作',
      width: 200,
      render: (_, record) => (
        <Space>
          <Select
            value={record.role}
            size="small"
            style={{ width: 90 }}
            onChange={(val) => handleRoleChange(record.id, val)}
            options={[
              { label: '用户', value: 'user' },
              { label: '管理员', value: 'admin' },
            ]}
          />
          <Button
            size="small"
            danger={record.status === 'active'}
            onClick={() => handleStatusToggle(record)}
          >
            {record.status === 'active' ? '禁用' : '启用'}
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <AppLayout>
      <div style={{ marginBottom: 16 }}>
        <Search
          placeholder="搜索用户名或邮箱"
          allowClear
          onSearch={(value) => {
            setKeyword(value);
            setPage(1);
          }}
          style={{ width: 300 }}
        />
      </div>
      <Table
        columns={columns}
        dataSource={users}
        rowKey="id"
        loading={loading}
        pagination={{
          current: page,
          pageSize: size,
          total,
          showTotal: (t) => `共 ${t} 条`,
          onChange: (p) => setPage(p),
        }}
      />
    </AppLayout>
  );
};

export default AdminUsersPage;
