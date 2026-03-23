package org.example.goalinproject.common.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class NotificationAsyncConfig {

    @Bean(name = "notificationExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10); // Mặc định có 10 "nhân viên" thường trực
        executor.setMaxPoolSize(50);  // Tăng cường lên tối đa 50 khi cao điểm
        executor.setQueueCapacity(500); // Hàng đợi chờ nếu cả 50 nhân viên đều bận
        executor.setThreadNamePrefix("Mail-Worker-");
        executor.initialize();
        return executor;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
