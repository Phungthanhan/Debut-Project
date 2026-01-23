package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscResultLevel;

@Data
public class DiscUnlockResultRequest {
    @NotNull(message = "Level không được để trống")
    private DiscResultLevel level; // Enum: none, basic, full
}
