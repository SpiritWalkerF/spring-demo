/**
 * 用户类型定义
 */
export interface User {
  id: string;
  username: string;
  email: string;
  age: number;
  createTime?: string;
}

/**
 * 用户表单类型
 */
export interface UserForm {
  username: string;
  email: string;
  age: number;
}

/**
 * 分页参数类型
 */
export interface PageParams {
  pageNum: number;
  pageSize: number;
}

/**
 * 分页结果类型
 */
export interface PageResult<T> {
  records: T[];
  total: number;
  size: number;
  current: number;
}
