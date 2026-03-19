package org.example.goalinproject.entity;
import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.crm.enums.TemplateType;

@Entity
@Table(name = "crm_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrmTemplate {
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
