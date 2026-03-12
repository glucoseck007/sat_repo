package co.fm.tms.common.entity;

import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
@Table(name = "tms_section")
public class TmsSection {
    @Id
    @GeneratedValue(generator = "section_id_gen")
    @GenericGenerator(name = "section_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "SC"))
    private String sectionId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String document;
    private String link;
    private String record;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted = false;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private TmsClass tmsClass;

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
