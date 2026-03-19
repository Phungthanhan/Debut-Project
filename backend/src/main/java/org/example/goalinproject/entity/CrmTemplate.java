package org.example.goalinproject.entity;
<<<<<<< HEAD
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.crm.enums.TemplateType;

@Entity
@Table(name = "crm_templates")
@Data
=======

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "crm_templates")
@Getter
@Setter
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmTemplate {
<<<<<<< HEAD
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private TemplateType type;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "variables_json", columnDefinition = "JSONB")
    private String variablesJson;

}
=======

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 50)
    private String type; // EMAIL hoặc SMS

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // Lưu danh sách biến dưới dạng JSONB (VD: ["student_name", "class_name"])
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "variables_json", columnDefinition = "jsonb")
    private String variablesJson;
}
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
