package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
class BlueprintRequiredTagId implements Serializable {
    private Long blueprintId;
    private Long tagId;
}

@Entity
@Table(name = "blueprint_required_tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(BlueprintRequiredTagId.class)
public class BlueprintRequiredTag {
    @Id
    @Column(name = "blueprint_id")
    private Long blueprintId;

    @Id
    @Column(name = "tag_id")
    private Long tagId;
}