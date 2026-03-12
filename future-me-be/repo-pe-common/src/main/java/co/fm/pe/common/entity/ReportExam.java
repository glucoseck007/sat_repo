package co.fm.pe.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "report_exam")
public class ReportExam {
    @Id
    @GeneratedValue(generator = "report_id_gen")
    @GenericGenerator(name = "report_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "RE"))
    private String reportExamId;
    private String examId;
    private String accountId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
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
