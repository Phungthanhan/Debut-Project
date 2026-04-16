// File: FeatureFlagToggleRequest.java
package org.example.goalinproject.system_governance.dto.request;
import lombok.Data;

@Data
public class FeatureFlagToggleRequest {
    private Boolean isEnabled;
    private String otp;
}
