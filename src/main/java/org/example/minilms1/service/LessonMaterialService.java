package org.example.minilms1.service;


import lombok.RequiredArgsConstructor;
import org.example.minilms1.entity.LessonMaterial;
import org.example.minilms1.entity.Status;
import org.example.minilms1.repository.LessonMaterialRepository;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.InputStream;
import java.util.List;
@Service
@RequiredArgsConstructor
public class LessonMaterialService {

    private final LessonMaterialRepository repository;
    private final MinioService minioService;

    @CacheEvict(value = "materials", key = "'lesson:' + #lessonId + ':materials'")
    public LessonMaterial upload(Long lessonId, String title, MultipartFile file) {
        String storedName = minioService.upload(file);

        LessonMaterial material = new LessonMaterial();
        material.setLessonId(lessonId);
        material.setTitle(title);
        material.setFileName(file.getOriginalFilename());
        material.setStoredName(storedName);
        material.setContentType(file.getContentType());
        material.setFileSize(file.getSize());

        return repository.save(material);
    }


    @Cacheable(value = "materials", key = "'lesson:' + #lessonId + ':materials'")
    public List<LessonMaterial> getLessonMaterials(Long lessonId) {
        return repository.findByLessonIdAndStatus(lessonId, Status.ACTIVE);
    }

    @CacheEvict(value = "materials", allEntries = true)
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @CacheEvict(value = "materials", allEntries = true)
    public LessonMaterial updateStatus(Long id, Status status) {
        LessonMaterial m = repository.findById(id).orElseThrow();
        m.setStatus(status);
        return repository.save(m);
    }

    public LessonMaterial getOne(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public InputStream download(Long id) {
        LessonMaterial m = getOne(id);
        return minioService.download(m.getStoredName());
    }
}