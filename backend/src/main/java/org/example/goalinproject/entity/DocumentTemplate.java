package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_templates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DocumentTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "blank_pdf_url", nullable = false, length = 500)
    private String blankPdfUrl;
    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "mapping_config", columnDefinition = "TEXT", nullable = false)
    private String mappingConfig;

    @Column(length = 50)
    @Builder.Default
    private String status = "ACTIVE";
}