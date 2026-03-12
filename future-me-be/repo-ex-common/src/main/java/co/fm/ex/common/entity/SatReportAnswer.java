package co.fm.ex.common.entity;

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
@Table(name = "sat_report_answer")
public class SatReportAnswer {
    @Id
    @GeneratedValue(generator = "report_answer_id_gen")
    @GenericGenerator(name = "report_answer_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "RA"))
    private String reportAnswerId;
    private String value;

    @ManyToOne
    @JoinColumn(name = "report_question_id", nullable = false)
    private SatReportQuestion satReportQuestion;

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
