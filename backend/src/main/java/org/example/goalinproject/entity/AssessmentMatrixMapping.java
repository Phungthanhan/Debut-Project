package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Data
@Entity
@Table(name = "assessment_matrix_mappings")
public class AssessmentMatrixMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disc_type", length = 5)
    private String discType;

    @Column(name = "holland_code_pattern", length = 10)
    private String hollandCodePattern;

    // Tùy chọn: Dùng String, hoặc dùng List<String> + @JdbcTypeCode nếu Spring Boot 3
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "recommended_careers", columnDefinition = "jsonb")
    private String recommendedCareers;

    @Column(name = "expert_advice", columnDefinition = "text")
    private String expertAdvice;
}
