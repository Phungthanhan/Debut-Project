package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Table(name = "crm_lead_tags")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(CrmLeadTag.CrmLeadTagId.class) // Dùng IdClass vì bảng này có Composite Primary Key (2 khóa chính)
public class CrmLeadTag {

    @Id
    @Column(name = "lead_id")
    private Long leadId;

    @Id
    @Column(name = "tag_id")
    private Long tagId;

    // Class đại diện cho Composite Key
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrmLeadTagId implements Serializable {
        private Long leadId;
        private Long tagId;
    }
}
