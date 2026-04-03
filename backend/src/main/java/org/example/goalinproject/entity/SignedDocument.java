package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "signed_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SignedDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private DocumentTemplate template;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "assigned_by", nullable = false)
    private Long assignedBy;

    @Column(length = 50)
    @Builder.Default
    private String status = "PENDING"; // PENDING, SIGNED, CANCELLED

    @Column(name = "signed_pdf_url", length = 500)
    private String signedPdfUrl;

    @Column(name = "file_hash")
    private String fileHash;

    @Column(name = "signer_ip")
    private String signerIp;

    @Column(name = "signer_user_agent", length = 500)
    private String signerUserAgent;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;
}