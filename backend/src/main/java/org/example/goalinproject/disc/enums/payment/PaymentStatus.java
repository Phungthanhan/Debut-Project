package org.example.goalinproject.disc.enums.payment;

public enum PaymentStatus {
    pending, // Lưu ý: Viết thường để khớp với DB Postgres
    paid,
    refunded,
    failed
}
