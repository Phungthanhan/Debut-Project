package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.Map;

@Data
public class TestSendRequest {
    private String recipient; // Email (như test@gmail.com) hoặc SĐT (như 0987654321)
    private Map<String, Object> testVariables; // Data giả để đắp vào mẫu gửi thử
}
