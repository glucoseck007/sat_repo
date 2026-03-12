package co.fm.id.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "qualification")
public class Qualification {
    @Id
    @GeneratedValue(generator = "qualification_id_gen")
    @GenericGenerator(name = "qualification_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "QLF"))
    private String qualificationId;

    @ManyToOne
    @JoinColumn(name = "tutor_id")
    private Tutor tutor;

    private String name;
    private String institution;
    private String fieldOfStudy;
    private String certImage;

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

