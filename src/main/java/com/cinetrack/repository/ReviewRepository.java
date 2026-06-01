package com.cinetrack.repository;

import com.cinetrack.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByMovieIdAndStatusOrderByCreatedAtDesc(Long movieId, Review.ReviewStatus status, Pageable pageable);

    Page<Review> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<Review> findByUserIdAndMovieId(Long userId, Long movieId);

    boolean existsByUserIdAndMovieId(Long userId, Long movieId);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.movie.id = :movieId AND r.status = 'PUBLISHED' ORDER BY r.likesCount DESC")
    List<Review> findTopReviewsForMovie(@Param("movieId") Long movieId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.movie.id = :movieId AND r.status = 'PUBLISHED'")
    Double calculateAverageRatingForMovie(@Param("movieId") Long movieId);

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.movie.id = :movieId AND r.status = 'PUBLISHED' GROUP BY r.rating ORDER BY r.rating")
    List<Object[]> getRatingDistributionForMovie(@Param("movieId") Long movieId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.movie.id = :movieId AND r.status = 'PUBLISHED'")
    long countPublishedReviewsForMovie(@Param("movieId") Long movieId);

    @Query("SELECT r FROM Review r JOIN FETCH r.movie JOIN FETCH r.user ORDER BY r.createdAt DESC")
    Page<Review> findAllWithDetails(Pageable pageable);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
}