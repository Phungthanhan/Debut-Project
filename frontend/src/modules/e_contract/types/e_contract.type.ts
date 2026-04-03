export interface DocumentTemplate {
  id: number;
  code: string;
  name: string;
  blankPdfUrl?: string;
  mappingConfig?: string;
}

export interface SignContractPayload {
  templateCode: string;
  base64Signature: string;
  formData: {
    fullName: string;
    cccd: string;
  };
}

export interface BulkAssignPayload {
  templateCodes: string[]; // Chữ s vì là mảng
  emails: string[];
}