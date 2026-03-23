package org.example.goalinproject.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlueprintMatchingTagId implements Serializable {
    private Long blueprintId;
    private Long tagId;
}
