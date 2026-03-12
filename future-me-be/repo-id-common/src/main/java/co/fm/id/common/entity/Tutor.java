package co.fm.id.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@DynamicUpdate
@Table(name = "tutor")
public class Tutor {
    @Id
    @GeneratedValue(generator = "tutor_id_gen")
    @GenericGenerator(name = "tutor_id_gen",
            strategy = "co.fm.common.framework.util.CustomIdGenerator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "TTR"))
    private String tutorId;

    @OneToOne
    @JoinColumn(name = "account_id")
    private Account account;

    private String avatar;
    private String videoLink;
    private String shortDescription;
    private String description;
    private Double rating;
    private int reviewCount;

    @OneToMany(mappedBy = "tutor", cascade = CascadeType.ALL)
    private List<Qualification> qualifications;

    @OneToMany(mappedBy = "tutor", cascade = CascadeType.ALL)
    private List<Experience> experiences;

    @OneToMany(mappedBy = "tutor", cascade = CascadeType.ALL)
    private List<Subject> subjects;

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
