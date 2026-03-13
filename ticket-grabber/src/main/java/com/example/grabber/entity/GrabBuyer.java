package com.example.grabber.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 乘客/购买人信息实体类
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
@TableName("grab_buyer")
public class GrabBuyer {

    /**
     * 购买人 ID（主键自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 证件类型：ID_CARD(身份证), PASSPORT(护照), OTHER(其他)
     */
    private String idType;

    /**
     * 证件号码
     */
    private String idNumber;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 关联用户 ID
     */
    private Long userId;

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
