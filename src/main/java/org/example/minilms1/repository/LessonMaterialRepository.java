package org.example.minilms1.repository;

import org.example.minilms1.entity.LessonMaterial;
import org.example.minilms1.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonMaterialRepository extends JpaRepository<LessonMaterial, Long> {

    // Title bo'yicha mavjudligini tekshirish
    boolean existsByTitle(String title);

    // Status bo'yicha topish
    List<LessonMaterial> findByStatus(Status status);

    // Title or description bo'yicha qidirish
    List<LessonMaterial> findByTitleContainingOrDescriptionContaining(String titleKeyword, String descriptionKeyword);

    // ID va Status bo'yicha topish
    Optional<LessonMaterial> findByIdAndStatus(Long id, Status status);

    // Title bo'yicha topish
    Optional<LessonMaterial> findByTitle(String title);

    List<LessonMaterial> findAllByLessonId(Long lessonId);
}