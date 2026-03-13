package com.example.grabber;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 抢票工具启动类
 *
 * ⚠️ 重要声明：本项目仅供学习浏览器自动化技术使用
 * 请勿用于违反任何网站服务条款或法律法规的场景
 * 使用者需自行承担法律责任
 *
 * @author Developer
 * @date 2024-01-01
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class TicketGrabberApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketGrabberApplication.class, args);
    }
}
