package org.example.goalinproject.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.crm.enums.LeadType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "crm_sale_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmSaleProfile {
    @Id
    private Long userId;
    @Column(name = "is_auto_receive")
    private Boolean isAutoReceive = true;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
