package org.example.minilms1.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.minilms1.service.LessonMaterialService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Lesson")
public class LessonController {

    private final LessonMaterialService lessonMaterialService;

    @PostMapping(path = "/{lessonId}/materials", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createLessonMaterial(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestPart(required = false) MultipartFile file,
            @PathVariable Long lessonId) {
        lessonMaterialService.createLessonMaterial(title, description, file, lessonId);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("message", "Upload Success")
        );
    }

    @GetMapping("/{lessonId}/materials")
    public ResponseEntity<?> getAllLessonMaterials(@PathVariable Long lessonId) {
        var materials = lessonMaterialService.getAll(lessonId);
        return ResponseEntity.ok(materials);
    }
}