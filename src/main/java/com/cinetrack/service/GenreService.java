package com.cinetrack.service;

import com.cinetrack.dto.GenreDto;
import com.cinetrack.entity.Genre;
import com.cinetrack.exception.ConflictException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Cacheable("genres")
    @Transactional(readOnly = true)
    public List<GenreDto> getAllGenres() {
        return genreRepository.findAllWithMovieCount().stream()
                .map(row -> {
                    Genre g = (Genre) row[0];
                    Long count = ((Number) row[1]).longValue();

                    return GenreDto.builder()
                            .id(g.getId())
                            .name(g.getName())
                            .nameRu(g.getNameRu())
                            .emoji(g.getEmoji())
                            .color(g.getColor())
                            .movieCount(count)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "genres", allEntries = true)
    public GenreDto createGenre(GenreDto.CreateGenreRequest request) {

        if (genreRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException("Genre already exists");
        }

        Genre genre = Genre.builder()
                .name(request.getName())
                .nameRu(request.getNameRu())
                .emoji(request.getEmoji())
                .color(request.getColor())
                .build();

        genre = genreRepository.save(genre);
        return toGenreDto(genre);
    }

    @Transactional
    @CacheEvict(value = "genres", allEntries = true)
    public void deleteGenre(Long id) {
        if (!genreRepository.existsById(id)) {
            throw new ResourceNotFoundException("Genre", "id", id);
        }
        genreRepository.deleteById(id);
    }

    public GenreDto toGenreDto(Genre g) {
        return GenreDto.builder()
                .id(g.getId())
                .name(g.getName())
                .nameRu(g.getNameRu())
                .emoji(g.getEmoji())
                .color(g.getColor())
                .build();
    }
}