export interface CertificateField {
  type: 'STUDENT_NAME' | 'COURSE_NAME' | 'CERT_CODE' | 'ISSUED_AT';
  x: number;
  y: number;
  fontSize: number;
}

export interface CertificateVerifyResponse {
  isValid: boolean;
  studentEmail?: string;
  courseName?: string;
  issuedAt?: string;
  certificateCode?: string;
  message: string;
}