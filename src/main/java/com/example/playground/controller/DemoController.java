package com.example.playground.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 示例 REST Controller，用于验证框架是否正常工作。
 *
 * <p>访问：
 * <ul>
 *   <li>GET http://localhost:8080/api/hello  → 返回欢迎信息</li>
 *   <li>GET http://localhost:8080/api/ping   → 返回当前时间</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
public class DemoController {

    /** 简单问候接口 */
    @GetMapping("/hello")
    public Map<String, Object> hello(
            @RequestParam(value = "name", defaultValue = "World") String name) {
        return Map.of(
                "message", "Hello, " + name + "!",
                "time", LocalDateTime.now().toString()
        );
    }

    /** 健康自检接口 */
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        return Map.of(
                "status", "UP",
                "time", LocalDateTime.now().toString()
        );
    }
}
