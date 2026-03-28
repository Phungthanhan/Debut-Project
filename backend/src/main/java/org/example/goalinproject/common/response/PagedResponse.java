package org.example.goalinproject.common.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PagedResponse<T> {
    private List<T> content;

    @JsonProperty("total_elements")
    private Long totalElements;
}
