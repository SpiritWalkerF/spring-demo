import axios from 'axios';
import { message } from 'antd';

// 创建 axios 实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
});

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const { code, message: msg, data } = response.data;

    if (code === 200) {
      return response.data;
    }

    // 业务错误提示
    message.error(msg || '请求失败');
    return Promise.reject(new Error(msg || '请求失败'));
  },
  (error) => {
    const { response } = error;
    const errorMsg = response?.data?.message || error.message || '网络错误';
    message.error(errorMsg);
    return Promise.reject(error);
  }
);

export default request;
