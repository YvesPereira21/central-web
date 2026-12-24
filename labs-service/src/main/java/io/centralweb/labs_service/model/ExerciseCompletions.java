package io.centralweb.labs_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "exercises_completions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_exercises_completions_user_exercise",
                columnNames = {"user_id", "exercise_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExerciseCompletions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Column(name = "completions_id", nullable = false)
    private UUID completionsId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "completed", nullable = false)
    private boolean completed = false;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;
}
