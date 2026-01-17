package org.example.minilms1.entity;

import jakarta.persistence.*;
import jdk.jshell.Snippet;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity (name = "lesson")
@Getter
@Setter
@Data
public class LessonMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 100, name = "lesson_id")
    private Long lessonId;

    @Column(length = 100, name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column (name = "file_name")
    private String fileName;

    @Column (name = "file_url")
    private String fileUrl;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "content_type")
    private String contentType;
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;


    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
