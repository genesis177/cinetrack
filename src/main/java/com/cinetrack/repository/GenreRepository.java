package com.cinetrack.repository;

import com.cinetrack.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    Optional<Genre> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT g FROM Genre g ORDER BY g.name ASC")
    List<Genre> findAllOrderedByName();

    @Query("SELECT g, COUNT(m) as movieCount FROM Genre g LEFT JOIN g.movies m GROUP BY g ORDER BY movieCount DESC")
    List<Object[]> findAllWithMovieCount();
}