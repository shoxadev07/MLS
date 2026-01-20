package org.example.minilms1.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.minilms1.dto.LessonMaterialResponse;
import org.example.minilms1.entity.LessonMaterial;
import org.example.minilms1.entity.Status;
import org.example.minilms1.service.LessonMaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@Tag(name = "Materials")
public class MaterialsController {

    private final LessonMaterialService lessonMaterialService;

    @GetMapping(path = "/{id}/download")
    public ResponseEntity<byte[]> downloadLessonMaterial(@PathVariable Long id) {

        try (InputStream is = lessonMaterialService.downloadLessonMaterials(id)) {

            byte[] bytes = is.readAllBytes();

            LessonMaterial lm = lessonMaterialService.getLessonMatirial(id);

            return ResponseEntity.ok()
                    //.contentType(MediaType.parseMediaType(contentType))
                    .header("Content-Disposition", "attachment; filename=" + lm.getOriginalName())
                    .body(bytes);
        } catch (Exception e) {
            return null;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLessonMaterial(@PathVariable Long id) {
        lessonMaterialService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLMInfo(@PathVariable Long id) {
        LessonMaterialResponse object = lessonMaterialService.getById(id);
        return ResponseEntity.ok(object);
    }

    @PatchMapping("{id}/status")
    public ResponseEntity<?> editStatus(@PathVariable Long id, @RequestParam String status) {
        lessonMaterialService.changeStatus(id, Status.valueOf(status));
        return ResponseEntity.ok().build();
    }

}
