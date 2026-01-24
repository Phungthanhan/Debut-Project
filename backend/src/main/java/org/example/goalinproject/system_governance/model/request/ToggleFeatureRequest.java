package org.example.goalinproject.system_governance.model.request;

import com.fasterxml.jackson.annotation.JsonProperty; // <-- Import cái này
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToggleFeatureRequest {
    @JsonProperty("isEnabled") // <--- BẮT BUỘC CÓ
    private Boolean isEnabled;

    private String otp;
}