package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.bo.UserBO;
import com.example.demo.common.constants.CommonConstants;
import com.example.demo.common.enums.BizErrEnum;
import com.example.demo.common.exception.BizException;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.vo.UserVO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<UserBO> findAll() {
        List<User> users = userMapper.selectList(null);
        return users.stream().map(this::convertToBO).collect(Collectors.toList());
    }

    @Override
    public Page<UserBO> findByPage(int pageNum, int pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> userPage = userMapper.selectPage(page, null);
        // 转换为 UserBO 分页
        Page<UserBO> boPage = new Page<>(pageNum, pageSize, userPage.getTotal());
        List<UserBO> boList = userPage.getRecords().stream()
                .map(this::convertToBO)
                .collect(Collectors.toList());
        boPage.setRecords(boList);
        return boPage;
    }

    @Override
    public Optional<UserBO> findById(Long id) {
        User user = userMapper.selectById(id);
        return Optional.ofNullable(user).map(this::convertToBO);
    }

    @Override
    public Optional<UserBO> findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        return Optional.ofNullable(user).map(this::convertToBO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserBO create(UserVO vo) {
        // 参数校验
        if (!StringUtils.hasText(vo.getUsername())) {
            throw new BizException(BizErrEnum.USER_NAME_IS_NULL);
        }

        // 检查用户名是否已存在
        Optional<UserBO> existing = findByUsername(vo.getUsername());
        if (existing.isPresent()) {
            throw new BizException(BizErrEnum.USER_NAME_ALREADY_EXISTS);
        }

        // 年龄校验
        if (vo.getAge() == null) {
            throw new BizException(BizErrEnum.USER_AGE_IS_NULL);
        }
        if (vo.getAge() < CommonConstants.USER_MIN_AGE || vo.getAge() > CommonConstants.USER_MAX_AGE) {
            throw new BizException(BizErrEnum.USER_AGE_OUT_OF_RANGE);
        }

        // 邮箱校验（如果提供）
        if (StringUtils.hasText(vo.getEmail()) && !vo.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BizException(BizErrEnum.USER_EMAIL_INVALID);
        }

        User user = new User(vo.getUsername(), vo.getEmail(), vo.getAge());
        userMapper.insert(user);
        return convertToBO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserBO update(Long id, UserVO vo) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(BizErrEnum.USER_NOT_FOUND);
        }

        // 更新字段
        if (StringUtils.hasText(vo.getEmail())) {
            if (!vo.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new BizException(BizErrEnum.USER_EMAIL_INVALID);
            }
            user.setEmail(vo.getEmail());
        }
        if (vo.getAge() != null) {
            if (vo.getAge() < CommonConstants.USER_MIN_AGE || vo.getAge() > CommonConstants.USER_MAX_AGE) {
                throw new BizException(BizErrEnum.USER_AGE_OUT_OF_RANGE);
            }
            user.setAge(vo.getAge());
        }
        user.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(user);
        return convertToBO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(BizErrEnum.USER_NOT_FOUND);
        }
        userMapper.deleteById(id);
    }

    /**
     * Entity 转 BO
     */
    private UserBO convertToBO(User user) {
        if (user == null) {
            return null;
        }
        return new UserBO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getAge(),
                user.getCreateTime(),
                user.getUpdateTime()
        );
    }
}
