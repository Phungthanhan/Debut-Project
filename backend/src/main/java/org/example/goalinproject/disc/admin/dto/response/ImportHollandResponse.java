package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ImportHollandResponse {
    private int successCount;
    private int errorCount;
    private List<String> errorMessages;
}