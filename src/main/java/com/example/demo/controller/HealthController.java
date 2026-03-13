package com.example.demo.controller;

import com.example.demo.common.result.ResultVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@RestController
public class HealthController {

    @Value("${spring.application.name:application}")
    private String applicationName;

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResultVO<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("application", applicationName);
        healthInfo.put("port", serverPort);
        healthInfo.put("timestamp", LocalDateTime.now().toString());

        return ResultVO.ok(healthInfo);
    }

    /**
     * 欢迎接口
     */
    @GetMapping("/")
    public ResultVO<String> welcome() {
        return ResultVO.ok("欢迎使用 Spring Boot Demo！访问 /api/users 查看用户管理接口。");
    }
}
