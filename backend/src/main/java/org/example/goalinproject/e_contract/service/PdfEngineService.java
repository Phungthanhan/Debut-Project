package org.example.goalinproject.e_contract.service;

import java.util.Map;

public interface PdfEngineService {
    byte[] signDocument(byte[] blankPdfBytes, String base64Signature, String mappingJson, Map<String, String> userData);
}