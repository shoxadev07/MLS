package org.example.minilms1.repository;

import org.example.minilms1.entity.LessonMaterial;
import org.example.minilms1.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface LessonMaterialRepository extends JpaRepository <LessonMaterial, Long> {
    List<LessonMaterial> findByLessonIdAndStatus(Long lessonId, Status status);
}
