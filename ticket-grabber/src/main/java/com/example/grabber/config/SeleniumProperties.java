package com.example.grabber.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Selenium 配置属性
 *
 * @author Developer
 * @date 2024-01-01
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "selenium")
public class SeleniumProperties {

    /**
     * 浏览器类型：chrome, firefox, edge
     */
    private String browser = "chrome";

    /**
     * 是否无头模式
     */
    private Boolean headless = false;

    /**
     * 隐式等待时间（秒）
     */
    private Integer implicitlyWait = 10;

    /**
     * 页面加载超时时间（秒）
     */
    private Integer pageLoadTimeout = 30;
}
