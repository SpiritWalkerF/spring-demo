import request from '@/utils/request';
import type { User, PageParams, PageResult } from '@/types';

/**
 * 获取所有用户列表
 */
export const getAllUsers = () => {
  return request.get<any, { data: User[] }>('/users');
};

/**
 * 分页查询用户
 */
export const getUserByPage = (params: PageParams) => {
  return request.get<any, { data: PageResult<User> }>('/users/page', { params });
};

/**
 * 根据 ID 获取用户
 */
export const getUserById = (id: string | number) => {
  return request.get<any, { data: User }>(`/users/${id}`);
};

/**
 * 创建用户
 */
export const createUser = (data: { username: string; email: string; age: number }) => {
  return request.post<any, { data: User }>('/users', data);
};

/**
 * 更新用户
 */
export const updateUser = (id: string | number, data: { username?: string; email?: string; age?: number }) => {
  return request.put<any, { data: User }>(`/users/${id}`, data);
};

/**
 * 删除用户
 */
export const deleteUser = (id: string | number) => {
  return request.delete<any, { data: void }>('/users/${id}');
};
