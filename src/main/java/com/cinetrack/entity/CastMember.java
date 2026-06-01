package com.cinetrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cast_members", indexes = {
        @Index(name = "idx_cast_movie", columnList = "movie_id"),
        @Index(name = "idx_cast_person_name", columnList = "personName")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "movie")
@EqualsAndHashCode(of = "id")
public class CastMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(nullable = false, length = 150)
    private String personName;

    @Column(length = 150)
    private String characterName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CastRole castRole;

    @Column(length = 500)
    private String photoUrl;

    private Integer orderIndex;

    public enum CastRole {
        ACTOR, DIRECTOR, WRITER, PRODUCER, COMPOSER, CINEMATOGRAPHER, EDITOR
    }
}