package org.example.goalinproject.customer_relationship_management.enums;

public enum NodeType {
    TRIGGER,              // Nút gốc (Bắt đầu)
    ACTION_SEND_EMAIL,    // Hành động gửi Email
    ACTION_SEND_ZALO,     // Hành động gửi Zalo
    DELAY,                // Thời gian trễ
    CONDITION             // Điều kiện rẽ nhánh
}
