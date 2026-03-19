package org.example.goalinproject.crm.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class SendBulkRequestDto {
    private Long templateId;
    private List<String> targetTags; // VD: ["#DuHoc", "#IELTS"]
    private List<String> excludeTags;
}