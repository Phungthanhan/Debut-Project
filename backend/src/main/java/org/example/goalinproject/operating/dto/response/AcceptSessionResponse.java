package org.example.goalinproject.operating.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.operating.dto.ConflictWarning;

import java.util.List;

@Data
@Builder
public class AcceptSessionResponse {
    private boolean success;
    private List<ConflictWarning> warnings;
}
