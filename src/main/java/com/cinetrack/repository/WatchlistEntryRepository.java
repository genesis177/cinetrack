package com.cinetrack.repository;

import com.cinetrack.entity.WatchlistEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchlistEntryRepository extends JpaRepository<WatchlistEntry, Long> {

    Optional<WatchlistEntry> findByUserIdAndMovieId(Long userId, Long movieId);

    boolean existsByUserIdAndMovieId(Long userId, Long movieId);

    Page<WatchlistEntry> findByUserIdOrderByUpdatedAtDesc(Long userId, Pageable pageable);

    Page<WatchlistEntry> findByUserIdAndStatusOrderByUpdatedAtDesc(
            Long userId, WatchlistEntry.WatchStatus status, Pageable pageable);

    List<WatchlistEntry> findByUserIdAndIsFavoriteTrue(Long userId);

    @Query("SELECT we FROM WatchlistEntry we JOIN FETCH we.movie WHERE we.user.id = :userId AND we.status = :status")
    List<WatchlistEntry> findByUserIdAndStatusWithMovie(@Param("userId") Long userId,
                                                        @Param("status") WatchlistEntry.WatchStatus status);

    @Query("SELECT we.status, COUNT(we) FROM WatchlistEntry we WHERE we.user.id = :userId GROUP BY we.status")
    List<Object[]> countByStatusForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(we) FROM WatchlistEntry we WHERE we.user.id = :userId AND we.status = 'COMPLETED'")
    long countCompletedByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(m.runtimeMinutes) FROM WatchlistEntry we JOIN we.movie m WHERE we.user.id = :userId AND we.status = 'COMPLETED' AND m.runtimeMinutes IS NOT NULL")
    Long sumWatchTimeByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT m) FROM WatchlistEntry we JOIN we.movie m JOIN m.genres g WHERE we.user.id = :userId AND g.id = :genreId")
    long countWatchedByGenre(@Param("userId") Long userId, @Param("genreId") Long genreId);
}