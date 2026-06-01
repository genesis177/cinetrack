package com.cinetrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "movies", indexes = {
        @Index(name = "idx_movies_title", columnList = "title"),
        @Index(name = "idx_movies_release_year", columnList = "releaseYear"),
        @Index(name = "idx_movies_avg_rating", columnList = "averageRating")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"reviews", "watchlistEntries", "genres", "cast"})
@EqualsAndHashCode(of = "id")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "movie_seq")
    @SequenceGenerator(name = "movie_seq", sequenceName = "movie_sequence", allocationSize = 1)
    private Long id;

    @Column(nullable = false, length = 255)
    @NotBlank
    @Size(max = 255)
    private String title;

    @Column(length = 255)
    private String originalTitle;

    @Column(columnDefinition = "TEXT")
    private String overview;

    @Column(length = 500)
    private String posterUrl;

    @Column(length = 500)
    private String backdropUrl;

    @Column(length = 500)
    private String trailerUrl;

    private Integer releaseYear;

    private LocalDate releaseDate;

    @Min(1)
    @Max(600)
    private Integer runtimeMinutes;

    @Column(length = 10)
    private String language;

    @Column(length = 50)
    private String country;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    @Builder.Default
    private Double averageRating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRatings = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalReviews = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MovieStatus status = MovieStatus.RELEASED;

    @Column(length = 20)
    private String mpaaRating;

    private Long budget;
    private Long revenue;

    @Column(length = 100)
    private String director;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "movie_genres",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @Builder.Default
    private Set<Genre> genres = new HashSet<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<WatchlistEntry> watchlistEntries = new ArrayList<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CastMember> cast = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum MovieStatus {
        RELEASED, IN_PRODUCTION, POST_PRODUCTION, CANCELLED, RUMORED
    }

    public void updateRating(double newRating, boolean isNew) {
        if (isNew) {
            double total = this.averageRating * this.totalRatings + newRating;
            this.totalRatings++;
            this.averageRating = Math.round((total / this.totalRatings) * 10.0) / 10.0;
        }
    }

    public void recalculateRating(double oldRating, double newRating) {
        if (this.totalRatings > 0) {
            double total = this.averageRating * this.totalRatings - oldRating + newRating;
            this.averageRating = Math.round((total / this.totalRatings) * 10.0) / 10.0;
        }
    }
}