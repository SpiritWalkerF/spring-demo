package com.example.grabber.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 抢购任务实体类
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
@TableName("grab_task")
public class GrabTask {

    /**
     * 任务 ID（主键自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务类型：concert(演唱会), train(火车票), product(商品)
     */
    private String taskType;

    /**
     * 目标 URL
     */
    private String targetUrl;

    /**
     * 抢购时间（定时任务触发时间）
     */
    private LocalDateTime grabTime;

    /**
     * 任务配置参数（JSON 格式）
     */
    @TableField("config_params")
    private String configParams;

    /**
     * 任务状态：0-待启动，1-运行中，2-已暂停，3-已完成，4-失败，5-已取消
     */
    private Integer status;

    /**
     * 执行结果信息
     */
    private String resultMessage;

    /**
     * 创建人 ID
     */
    private Long creatorId;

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
