package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.bo.UserBO;
import com.example.demo.vo.UserVO;
import java.util.List;
import java.util.Optional;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 查询所有用户
     * @return 用户列表
     */
    List<UserBO> findAll();

    /**
     * 分页查询用户
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    IPage<UserBO> findByPage(int pageNum, int pageSize);

    /**
     * 根据 ID 查询用户
     * @param id 用户 ID
     * @return 用户信息
     */
    Optional<UserBO> findById(Long id);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    Optional<UserBO> findByUsername(String username);

    /**
     * 创建用户
     * @param vo 用户视图对象
     * @return 创建的用户
     */
    UserBO create(UserVO vo);

    /**
     * 更新用户
     * @param id 用户 ID
     * @param vo 用户视图对象
     * @return 更新后的用户
     */
    UserBO update(Long id, UserVO vo);

    /**
     * 删除用户
     * @param id 用户 ID
     */
    void deleteById(Long id);
}
