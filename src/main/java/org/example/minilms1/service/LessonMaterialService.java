package org.example.minilms1.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.minilms1.dto.LessonMaterialResponse;
import org.example.minilms1.entity.LessonMaterial;
import org.example.minilms1.entity.Status;
import org.example.minilms1.repository.LessonMaterialRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LessonMaterialService {

    private final LessonMaterialRepository lessonMaterialRepository;
    private final MinioService minioService;
    private final StringRedisTemplate stringRedisTemplate;

    @Transactional
    public void createLessonMaterial(String title, String description, MultipartFile file, Long lessonId) {
        log.info("Creating lesson material: {}", title);

        if (lessonMaterialRepository.existsByTitle(title)) {
            throw new IllegalArgumentException("Lesson material with title already exists: " + title);
        }

        String key = minioService.upload(file, "lesson-material");


        LessonMaterial lessonMaterial = LessonMaterial.builder()
                .title(title)
                .lessonId(lessonId)
                .key(key)
                .size(file.getSize())
                .originalName(file.getOriginalFilename())
                .description(description)
                .status(Status.ACTIVE)
                .build();

        LessonMaterial save = lessonMaterialRepository.save(lessonMaterial);

        stringRedisTemplate.opsForValue().set(save.getId().toString(), key);
    }

    @Transactional
    public void changeStatus(Long id, Status newStatus) {

        LessonMaterial lessonMaterial = lessonMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson material not found with ID: " + id));

        lessonMaterial.setStatus(newStatus);
        lessonMaterial.setUpdatedAt(LocalDateTime.now());
        lessonMaterialRepository.save(lessonMaterial);
    }

    public InputStream downloadLessonMaterials(Long id) {

        /*LessonMaterial lessonMaterial = lessonMaterialRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson material with id " + id + " does not exist"));

        if (!lessonMaterial.getStatus().equals(Status.ACTIVE)) {
            throw new IllegalArgumentException("Lesson material with id " + id + " is not active.");
        }

        String key = lessonMaterial.getKey();*/

        String key = stringRedisTemplate.opsForValue().get(id.toString());

        return minioService.download(key);
    }

    public LessonMaterial getLessonMatirial(Long id) {

        return lessonMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson material with id " + id + " does not exist"));
    }

    public void delete(Long id) {
        LessonMaterial lessonMaterial = lessonMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson material not found with ID: " + id));

        minioService.delete(lessonMaterial.getKey());

        lessonMaterialRepository.delete(lessonMaterial);
    }

    public List<LessonMaterialResponse> getAll(Long lessonId) {
        List<LessonMaterial> all = lessonMaterialRepository.findAllByLessonId(lessonId);

        return all.stream()
                .map(lm -> LessonMaterialResponse.builder()
                        .id(lm.getId())
                        .title(lm.getTitle())
                        .description(lm.getDescription())
                        .key(lm.getKey())
                        .createdAt(lm.getCreatedAt())
                        .status(lm.getStatus())
                        .build())
                .toList();
    }

    public LessonMaterialResponse getById(Long id) {
        LessonMaterial lessonMaterial = lessonMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson material with id " + id + " does not exist"));

        return LessonMaterialResponse.builder()
                .id(lessonMaterial.getId())
                .title(lessonMaterial.getTitle())
                .description(lessonMaterial.getDescription())
                .key(lessonMaterial.getKey())
                .createdAt(lessonMaterial.getCreatedAt())
                .status(lessonMaterial.getStatus())
                .build();
    }
}