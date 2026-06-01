package com.cinetrack.repository;

import com.cinetrack.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {

    Optional<Movie> findByTitleIgnoreCase(String title);

    Page<Movie> findByReleaseDateIsNotNull(Pageable pageable);

    @Query("SELECT m FROM Movie m JOIN FETCH m.genres WHERE m.id = :id")
    Optional<Movie> findByIdWithGenres(@Param("id") Long id);

    @Query("SELECT m FROM Movie m JOIN FETCH m.genres JOIN FETCH m.cast WHERE m.id = :id")
    Optional<Movie> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT m FROM Movie m JOIN m.genres g WHERE g.id = :genreId")
    Page<Movie> findByGenreId(@Param("genreId") Long genreId, Pageable pageable);

    @Query("SELECT m FROM Movie m WHERE " +
            "(LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.originalTitle) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.director) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Movie> searchMovies(@Param("query") String query, Pageable pageable);

    @Query("SELECT m FROM Movie m ORDER BY m.averageRating DESC, m.totalRatings DESC")
    List<Movie> findTopRated(Pageable pageable);

    @Query("SELECT m FROM Movie m ORDER BY m.createdAt DESC")
    List<Movie> findRecentlyAdded(Pageable pageable);

    @Query("SELECT m FROM Movie m WHERE m.releaseYear = :year ORDER BY m.averageRating DESC")
    List<Movie> findByYear(@Param("year") Integer year, Pageable pageable);

    @Query("SELECT m FROM Movie m WHERE m.averageRating >= :minRating AND m.totalRatings >= :minVotes ORDER BY m.averageRating DESC")
    Page<Movie> findHighlyRated(@Param("minRating") Double minRating, @Param("minVotes") Integer minVotes, Pageable pageable);

    @Query("SELECT DISTINCT m FROM Movie m JOIN m.watchlistEntries we WHERE we.user.id = :userId AND we.status = 'COMPLETED' ORDER BY we.watchedDate DESC")
    Page<Movie> findWatchedByUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT m.releaseYear, COUNT(m) FROM Movie m WHERE m.releaseYear IS NOT NULL GROUP BY m.releaseYear ORDER BY m.releaseYear DESC")
    List<Object[]> countByYear();

    @Query("SELECT COUNT(m) FROM Movie m")
    long countAllMovies();
}