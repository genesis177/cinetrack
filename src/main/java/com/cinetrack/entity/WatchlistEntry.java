package com.cinetrack.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "watchlist_entries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "movie_id"}),
        indexes = {
                @Index(name = "idx_watchlist_user", columnList = "user_id"),
                @Index(name = "idx_watchlist_status", columnList = "status")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"user", "movie"})
@EqualsAndHashCode(of = "id")
public class WatchlistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "watchlist_seq")
    @SequenceGenerator(name = "watchlist_seq", sequenceName = "watchlist_sequence", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private WatchStatus status = WatchStatus.PLAN_TO_WATCH;

    private LocalDate watchedDate;

    @Column(length = 500)
    private String personalNote;

    @Column(nullable = false)
    @Builder.Default
    private boolean isFavorite = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer reWatchCount = 0;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum WatchStatus {
        PLAN_TO_WATCH("Планирую посмотреть"),
        WATCHING("Смотрю"),
        COMPLETED("Просмотрено"),
        ON_HOLD("На паузе"),
        DROPPED("Брошено");

        private final String label;

        WatchStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}