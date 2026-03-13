package com.example.grabber.enums;

/**
 * 抢购任务状态枚举
 *
 * @author Developer
 * @date 2024-01-01
 */
public enum GrabTaskStatusEnum {

    /**
     * 待启动
     */
    PENDING("待启动", 0),

    /**
     * 运行中
     */
    RUNNING("运行中", 1),

    /**
     * 已暂停
     */
    PAUSED("已暂停", 2),

    /**
     * 已完成
     */
    COMPLETED("已完成", 3),

    /**
     * 失败
     */
    FAILED("失败", 4),

    /**
     * 已取消
     */
    CANCELLED("已取消", 5);

    private final String description;
    private final int code;

    GrabTaskStatusEnum(String description, int code) {
        this.description = description;
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public int getCode() {
        return code;
    }
}
