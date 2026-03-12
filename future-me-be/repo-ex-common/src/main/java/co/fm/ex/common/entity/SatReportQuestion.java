package co.fm.ex.common.entity;

import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sat_report_question")
public class SatReportQuestion {
    @Id
    @GeneratedValue(generator = "report_question_id_gen")
    @GenericGenerator(name = "report_question_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "RQ"))
    private String reportQuestionId;

    @ManyToOne
    @JoinColumn(name = "report_exam_id", nullable = false)
    private SatReportExam reportExam;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private SatQuestion question;
    @OneToMany(mappedBy = "satReportQuestion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SatReportAnswer> satReportAnswers;
    private Boolean isCorrect;
    private String progress;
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
