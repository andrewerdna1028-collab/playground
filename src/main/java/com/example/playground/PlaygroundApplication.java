package com.example.playground;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 主启动类。
 *
 * <p>启动方式：
 * <ul>
 *   <li>IDE 中直接运行此类的 main 方法</li>
 *   <li>命令行：mvn spring-boot:run</li>
 *   <li>打包后：java -jar target/playground-0.0.1-SNAPSHOT.jar</li>
 * </ul>
 */
@SpringBootApplication
public class PlaygroundApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlaygroundApplication.class, args);
    }

}
