package com.tracker.job_tracker.Model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name =  "status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    private JobApplication.Status oldStatus;

    @Enumerated(EnumType.STRING)
    private JobApplication.Status newStatus;

    private LocalDateTime changedAt;

    @PrePersist
    protected void onCreate(){
        changedAt = LocalDateTime.now();
    }

}
