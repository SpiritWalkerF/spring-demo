package com.example.grabber.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付账户信息实体类
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
@TableName("grab_payment")
public class GrabPayment {

    /**
     * 支付账户 ID（主键自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 支付类型：ALIPAY(支付宝), WECHAT(微信), BANK(银行卡)
     */
    private String paymentType;

    /**
     * 支付账号（加密存储）
     */
    private String account;

    /**
     * 支付密码（加密存储）
     */
    private String password;

    /**
     * 关联用户 ID
     */
    private Long userId;

    /**
     * 是否默认支付方式：0-否，1-是
     */
    private Integer isDefault;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
}
