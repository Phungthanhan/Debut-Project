package org.example.goalinproject.common.config; // Đổi lại package cho đúng với thư mục của bạn

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class EntityCountRunner implements CommandLineRunner {

    @Autowired
    private EntityManager entityManager;

    @Override
    public void run(String... args) throws Exception {
        // Hàm này sẽ tự động chạy ngay sau khi Spring Boot khởi động xong
        int realEntityCount = entityManager.getMetamodel().getEntities().size();
        System.out.println("\n=======================================================");
        System.out.println(" SỐ LƯỢNG ENTITY BACKEND ĐANG LOAD THỰC TẾ: " + realEntityCount);
        System.out.println("=======================================================\n");
    }
}