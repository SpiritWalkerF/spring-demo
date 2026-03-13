package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.result.ResultVO;
import com.example.demo.bo.UserBO;
import com.example.demo.service.UserService;
import com.example.demo.vo.UserVO;
import com.example.demo.vo.UserResultVO;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取所有用户列表
     * @return 用户列表
     */
    @GetMapping
    public ResultVO<List<UserResultVO>> getAllUsers() {
        List<UserBO> userBOList = userService.findAll();
        List<UserResultVO> resultVOList = userBOList.stream()
                .map(this::convertToResultVO)
                .collect(Collectors.toList());
        return ResultVO.ok(resultVOList);
    }

    /**
     * 分页查询用户
     * @param pageNum 页码（默认 1）
     * @param pageSize 每页大小（默认 10）
     * @return 分页结果
     */
    @GetMapping("/page")
    public ResultVO<IPage<UserResultVO>> getUserByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<UserBO> userPage = userService.findByPage(pageNum, pageSize);
        IPage<UserResultVO> resultPage = userPage.convert(this::convertToResultVO);
        return ResultVO.ok(resultPage);
    }

    /**
     * 根据 ID 获取用户
     * @param id 用户 ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResultVO<UserResultVO> getUserById(@PathVariable Long id) {
        return userService.findById(id)
                .map(user -> ResultVO.ok(convertToResultVO(user)))
                .orElseThrow(() -> new com.example.demo.common.exception.BizException(
                        com.example.demo.common.enums.BizErrEnum.USER_NOT_FOUND));
    }

    /**
     * 创建用户
     * @param vo 用户视图对象
     * @return 创建的用户
     */
    @PostMapping
    public ResultVO<UserResultVO> createUser(@Valid @RequestBody UserVO vo) {
        UserBO userBO = userService.create(vo);
        return ResultVO.ok("用户创建成功", convertToResultVO(userBO));
    }

    /**
     * 更新用户
     * @param id 用户 ID
     * @param vo 用户视图对象
     * @return 更新后的用户
     */
    @PutMapping("/{id}")
    public ResultVO<UserResultVO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserVO vo) {
        UserBO userBO = userService.update(id, vo);
        return ResultVO.ok("用户更新成功", convertToResultVO(userBO));
    }

    /**
     * 删除用户
     * @param id 用户 ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ResultVO.ok("用户删除成功", null);
    }

    /**
     * BO 转 ResultVO
     */
    private UserResultVO convertToResultVO(UserBO userBO) {
        if (userBO == null) {
            return null;
        }
        return new UserResultVO(
                userBO.getId(),
                userBO.getUsername(),
                userBO.getEmail(),
                userBO.getAge(),
                userBO.getCreateTime()
        );
    }
}
