package org.example.goalinproject;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableCaching
public class GoalinProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoalinProjectApplication.class, args);
    }
    @PostConstruct
    public void init() {
        // Ép toàn bộ ứng dụng chạy theo giờ Việt Nam (GMT+7)
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        System.out.println("✅ TimeZone đã được thiết lập về: Asia/Ho_Chi_Minh");
    }
}
