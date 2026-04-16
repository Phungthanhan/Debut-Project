package org.example.goalinproject.coaching_group.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatorResponse {
    private Long id;
    private String fullName;
    private String email;
}
