package org.example.goalinproject.terms.dto.request;

import lombok.Data;
import org.example.goalinproject.terms.enums.TermType;

@Data
public class CreateTermRequest {
    private String title;
    private String content;
    private TermType termType;
    private Long referenceId;
    private String version;
    private Boolean isActive;
}
