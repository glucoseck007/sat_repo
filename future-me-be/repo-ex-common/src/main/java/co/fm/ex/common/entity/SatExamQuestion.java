package co.fm.ex.common.entity;

import co.fm.ex.common.entity.id.SatExamQuestionId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sat_exam_question")
@IdClass(SatExamQuestionId.class)
public class SatExamQuestion {
    @Id
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private SatExam exam;

    @Id
    @ManyToOne
    @JoinColumn(name = "question_id")
    private SatQuestion question;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted = false;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
