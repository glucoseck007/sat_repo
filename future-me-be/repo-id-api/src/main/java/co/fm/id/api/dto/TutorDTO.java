package co.fm.id.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TutorDTO {
    private String tutorId;
    private String videoLink;
    private String shortDescription;
    private String description;
    private Double rating;
    private int reviewCount;
    private List<QualificationDetails> qualifications;
    private List<ExperienceDetails> experiences;
    private List<SubjectDetails> subjects;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QualificationDetails {
        private String qualificationId;
        private String name;
        private String institution;
        private String fieldOfStudy;
        private String certImage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceDetails {
        private String experienceId;
        private String name;
        private String position;
        private String description;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String relevantSubject;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubjectDetails {
        private String subjectId;
        private String name;
        private String description;
    }
}
