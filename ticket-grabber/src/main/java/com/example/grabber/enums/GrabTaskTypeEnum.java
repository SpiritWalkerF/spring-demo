package com.example.grabber.enums;

/**
 * 抢购任务类型枚举
 *
 * @author Developer
 * @date 2024-01-01
 */
public enum GrabTaskTypeEnum {

    /**
     * 演唱会门票
     */
    CONCERT_TICKET("演唱会门票", "ticket"),

    /**
     * 火车票
     */
    TRAIN_TICKET("火车票", "train"),

    /**
     * 商品抢购（如茅台）
     */
    PRODUCT_GRAB("商品抢购", "product"),

    /**
     * 电影票
     */
    MOVIE_TICKET("电影票", "movie"),

    /**
     * 通用类型
     */
    GENERAL("通用类型", "general");

    private final String description;
    private final String code;

    GrabTaskTypeEnum(String description, String code) {
        this.description = description;
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }
}
