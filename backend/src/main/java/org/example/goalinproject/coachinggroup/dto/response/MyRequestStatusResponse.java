package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MyRequestStatusResponse {
    private Long id;
    private String status;

    @JsonProperty("topicInterest")
    private String topicInterest;

    @JsonProperty("currentLevel")
    private String currentLevel;

    @JsonProperty("painPoints")
    private String painPoints;

    @JsonProperty("priorityFactor")
    private String priorityFactor;

    @JsonProperty("availabilitySlots")
    private List<String> availabilitySlots;

    @JsonProperty("depositAmount")
    private BigDecimal depositAmount;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    private String message;

    @JsonProperty("queuePosition") // 🔥 Sửa queue_position -> queuePosition
    private Integer queuePosition;

    // 🔥🔥 QUAN TRỌNG NHẤT: Sửa 2 dòng dưới này 👇
    @JsonProperty("matchedClass") // Sửa matched_class -> matchedClass
    private MatchedClassInfo matchedClass;

    @JsonProperty("paymentInfo") // Sửa payment_info -> paymentInfo
    private PaymentInfo paymentInfo;
}