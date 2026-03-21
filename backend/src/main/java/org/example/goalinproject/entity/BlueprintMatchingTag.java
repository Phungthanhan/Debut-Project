package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Table(name = "blueprint_matching_tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(BlueprintMatchingTagId.class)
public class BlueprintMatchingTag {
    @Id
    @Column(name = "blueprint_id")
    private Long blueprintId;

    @Id
    @Column(name = "tag_id")
    private Long tagId;
}