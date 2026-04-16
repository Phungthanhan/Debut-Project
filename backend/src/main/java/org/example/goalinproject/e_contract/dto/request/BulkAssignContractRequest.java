package org.example.goalinproject.e_contract.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class BulkAssignContractRequest {
    private List<String> templateCodes;
    private List<String> emails; // Danh sách email dán vào từ Frontend (giống Outlook)
}