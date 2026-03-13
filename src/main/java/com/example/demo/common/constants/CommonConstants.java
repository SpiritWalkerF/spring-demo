package com.example.demo.common.constants;

/**
 * 公共常量类
 */
public final class CommonConstants {

    private CommonConstants() {
        // 私有构造，防止实例化
    }

    /* --------------------------------------------- 用户相关常量 start --------------------------------------------- */
    /**
     * 用户名最小长度
     */
    public static final int USER_NAME_MIN_LENGTH = 3;

    /**
     * 用户名最大长度
     */
    public static final int USER_NAME_MAX_LENGTH = 20;

    /**
     * 用户最小年龄
     */
    public static final int USER_MIN_AGE = 1;

    /**
     * 用户最大年龄
     */
    public static final int USER_MAX_AGE = 150;
    /* --------------------------------------------- 用户相关常量 end --------------------------------------------- */

    /* --------------------------------------------- 分页相关常量 start --------------------------------------------- */
    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 默认每页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大每页大小
     */
    public static final int MAX_PAGE_SIZE = 100;
    /* --------------------------------------------- 分页相关常量 end --------------------------------------------- */

    /* --------------------------------------------- 通用常量 start --------------------------------------------- */
    /**
     * 是/真/1
     */
    public static final Integer YES = 1;

    /**
     * 否/假/0
     */
    public static final Integer NO = 0;

    /**
     * 成功标识
     */
    public static final String SUCCESS = "success";

    /**
     * 失败标识
     */
    public static final String FAIL = "fail";
    /* --------------------------------------------- 通用常量 end --------------------------------------------- */
}
