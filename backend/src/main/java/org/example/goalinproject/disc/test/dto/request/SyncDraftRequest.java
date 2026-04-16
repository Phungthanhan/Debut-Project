package org.example.goalinproject.disc.test.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class SyncDraftRequest {
    private List<DraftAnswerRequest> answers;
}
