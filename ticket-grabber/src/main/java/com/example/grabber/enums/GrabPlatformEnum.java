package com.example.grabber.enums;

/**
 * 抢购平台枚举
 *
 * @author Developer
 * @date 2024-01-01
 */
public enum GrabPlatformEnum {

    /**
     * 京东
     */
    JD("京东", "jd", "https://www.jd.com"),

    /**
     * 天猫
     */
    TMALL("天猫", "tmall", "https://www.tmall.com"),

    /**
     * 淘宝
     */
    TAOBAO("淘宝", "taobao", "https://www.taobao.com"),

    /**
     * 大麦网（演唱会门票）
     */
    DAMAI("大麦网", "damai", "https://www.damai.cn"),

    /**
     * 12306（火车票）
     */
    RAILWAY_12306("12306", "12306", "https://www.12306.cn"),

    /**
     * 猫眼电影（电影票）
     */
    MAOYAN("猫眼电影", "maoyan", "https://www.maoyan.com"),

    /**
     * 通用平台
     */
    GENERAL("通用平台", "general", "");

    private final String description;
    private final String code;
    private final String baseUrl;

    GrabPlatformEnum(String description, String code, String baseUrl) {
        this.description = description;
        this.code = code;
        this.baseUrl = baseUrl;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * 根据代码获取平台
     */
    public static GrabPlatformEnum fromCode(String code) {
        if (code == null) {
            return GENERAL;
        }
        for (GrabPlatformEnum platform : values()) {
            if (platform.code.equalsIgnoreCase(code) ||
                platform.description.contains(code)) {
                return platform;
            }
        }
        return GENERAL;
    }
}
