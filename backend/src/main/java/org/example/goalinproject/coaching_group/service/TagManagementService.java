package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.CreateTagRequest;
import org.example.goalinproject.coaching_group.dto.response.TagResponse;

import java.util.List;

public interface TagManagementService {
    TagResponse createTag(CreateTagRequest request);
    List<TagResponse> getAllTags();
    Boolean deleteTag(Long id);
}
