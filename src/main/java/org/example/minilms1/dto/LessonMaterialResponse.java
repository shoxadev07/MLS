package org.example.minilms1.dto;

import lombok.Builder;
import org.example.minilms1.entity.Status;

import java.time.LocalDateTime;

@Builder
public record LessonMaterialResponse(
        Long id,
        String title,
        String description,
        Long lessonId,
        String key,
        Status status,
        LocalDateTime createdAt
) {
}
