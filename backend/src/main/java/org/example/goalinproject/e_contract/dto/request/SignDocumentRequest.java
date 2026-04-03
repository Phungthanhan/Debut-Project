package org.example.goalinproject.e_contract.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class SignDocumentRequest {
    @NotBlank
    private String templateCode; // Để biết đang ký hợp đồng loại nào
    @NotBlank
    private String base64Signature; // Ảnh chữ ký
    private Map<String, String> formData;
}
