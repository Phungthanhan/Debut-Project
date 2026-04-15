package org.example.goalinproject.lms.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffiliateDropdownResponse {
    private Long userId;
    private String email;
    private String fullName;
}
