package com.cinetrack.service;

import com.cinetrack.dto.*;
import com.cinetrack.entity.*;
import com.cinetrack.exception.BadRequestException;
import com.cinetrack.exception.ConflictException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.repository.*;
import com.cinetrack.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ReviewRepository reviewRepository;
    private final WatchlistEntryRepository watchlistEntryRepository;

    @Transactional(readOnly = true)
    public PagedResponse<MovieDto.MovieSummary> searchMovies(MovieDto.MovieFilterRequest filter, Authentication auth) {
        Specification<Movie> spec = buildMovieSpec(filter);

        Sort sort = buildSort(filter.getSortBy(), filter.getSortDir());
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        Page<Movie> page = movieRepository.findAll(spec, pageable);
        Long userId = extractUserId(auth);

        return PagedResponse.of(page.map(movie -> toMovieSummary(movie, userId)));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "movieDetail", key = "#id")
    public MovieDto.MovieDetail getMovieDetail(Long id, Authentication auth) {
        Movie movie = movieRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", "id", id));

        Long userId = extractUserId(auth);
        String watchStatus = null;
        ReviewDto.ReviewDetail userReview = null;

        if (userId != null) {
            watchlistEntryRepository.findByUserIdAndMovieId(userId, id)
                    .ifPresent(we -> {});
            Optional<WatchlistEntry> we = watchlistEntryRepository.findByUserIdAndMovieId(userId, id);
            watchStatus = we.map(w -> w.getStatus().name()).orElse(null);

            reviewRepository.findByUserIdAndMovieId(userId, id)
                    .map(r -> toReviewDetail(r, userId));
            userReview = reviewRepository.findByUserIdAndMovieId(userId, id)
                    .map(r -> toReviewDetail(r, userId)).orElse(null);
        }

        List<ReviewDto.ReviewSummary> topReviews = reviewRepository
                .findTopReviewsForMovie(id, PageRequest.of(0, 5))
                .stream().map(r -> toReviewSummary(r)).collect(Collectors.toList());

        List<Object[]> rawDist = reviewRepository.getRatingDistributionForMovie(id);
        MovieDto.RatingDistribution dist = buildRatingDistribution(rawDist);

        return MovieDto.MovieDetail.builder()
                .id(movie.getId()).title(movie.getTitle()).originalTitle(movie.getOriginalTitle())
                .overview(movie.getOverview()).posterUrl(movie.getPosterUrl())
                .backdropUrl(movie.getBackdropUrl()).trailerUrl(movie.getTrailerUrl())
                .releaseYear(movie.getReleaseYear()).releaseDate(movie.getReleaseDate())
                .runtimeMinutes(movie.getRuntimeMinutes()).language(movie.getLanguage())
                .country(movie.getCountry()).averageRating(movie.getAverageRating())
                .totalRatings(movie.getTotalRatings()).totalReviews(movie.getTotalReviews())
                .status(movie.getStatus()).mpaaRating(movie.getMpaaRating())
                .budget(movie.getBudget()).revenue(movie.getRevenue()).director(movie.getDirector())
                .createdAt(movie.getCreatedAt())
                .genres(movie.getGenres().stream().map(this::toGenreDto).collect(Collectors.toList()))
                .cast(movie.getCast().stream()
                        .sorted(Comparator.comparingInt(c -> c.getOrderIndex() == null ? 999 : c.getOrderIndex()))
                        .map(this::toCastMemberDto).collect(Collectors.toList()))
                .topReviews(topReviews).ratingDistribution(dist)
                .userWatchStatus(watchStatus).userReview(userReview)
                .build();
    }

    @Transactional
    @CacheEvict(value = "movieDetail", allEntries = true)
    public MovieDto.MovieDetail createMovie(MovieDto.CreateMovieRequest request) {
        Set<Genre> genres = new HashSet<>();
        if (request.getGenreIds() != null) {
            genres = new HashSet<>(genreRepository.findAllById(request.getGenreIds()));
        }

        Movie movie = Movie.builder()
                .title(request.getTitle()).originalTitle(request.getOriginalTitle())
                .overview(request.getOverview()).posterUrl(request.getPosterUrl())
                .backdropUrl(request.getBackdropUrl()).trailerUrl(request.getTrailerUrl())
                .releaseYear(request.getReleaseYear()).releaseDate(request.getReleaseDate())
                .runtimeMinutes(request.getRuntimeMinutes()).language(request.getLanguage())
                .country(request.getCountry()).status(request.getStatus() != null ? request.getStatus() : Movie.MovieStatus.RELEASED)
                .mpaaRating(request.getMpaaRating()).budget(request.getBudget())
                .revenue(request.getRevenue()).director(request.getDirector())
                .genres(genres).build();

        if (request.getCast() != null) {
            List<CastMember> castMembers = request.getCast().stream().map(c -> {
                CastMember cm = new CastMember();
                cm.setMovie(movie);
                cm.setPersonName(c.getPersonName());
                cm.setCharacterName(c.getCharacterName());
                cm.setCastRole(c.getCastRole());
                cm.setPhotoUrl(c.getPhotoUrl());
                cm.setOrderIndex(c.getOrderIndex());
                return cm;
            }).collect(Collectors.toList());
            movie.getCast().addAll(castMembers);
        }

        Movie saved = movieRepository.save(movie);
        log.info("Created movie: {} (id={})", saved.getTitle(), saved.getId());
        return getMovieDetail(saved.getId(), null);
    }

    @Transactional
    @CacheEvict(value = "movieDetail", key = "#id")
    public MovieDto.MovieDetail updateMovie(Long id, MovieDto.UpdateMovieRequest request) {
        Movie movie = movieRepository.findByIdWithGenres(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", "id", id));

        if (request.getTitle() != null) movie.setTitle(request.getTitle());
        if (request.getOriginalTitle() != null) movie.setOriginalTitle(request.getOriginalTitle());
        if (request.getOverview() != null) movie.setOverview(request.getOverview());
        if (request.getPosterUrl() != null) movie.setPosterUrl(request.getPosterUrl());
        if (request.getBackdropUrl() != null) movie.setBackdropUrl(request.getBackdropUrl());
        if (request.getTrailerUrl() != null) movie.setTrailerUrl(request.getTrailerUrl());
        if (request.getReleaseYear() != null) movie.setReleaseYear(request.getReleaseYear());
        if (request.getReleaseDate() != null) movie.setReleaseDate(request.getReleaseDate());
        if (request.getRuntimeMinutes() != null) movie.setRuntimeMinutes(request.getRuntimeMinutes());
        if (request.getLanguage() != null) movie.setLanguage(request.getLanguage());
        if (request.getCountry() != null) movie.setCountry(request.getCountry());
        if (request.getStatus() != null) movie.setStatus(request.getStatus());
        if (request.getMpaaRating() != null) movie.setMpaaRating(request.getMpaaRating());
        if (request.getBudget() != null) movie.setBudget(request.getBudget());
        if (request.getRevenue() != null) movie.setRevenue(request.getRevenue());
        if (request.getDirector() != null) movie.setDirector(request.getDirector());
        if (request.getGenreIds() != null) {
            Set<Genre> genres = new HashSet<>(genreRepository.findAllById(request.getGenreIds()));
            movie.setGenres(genres);
        }

        movieRepository.save(movie);
        return getMovieDetail(id, null);
    }

    @Transactional
    @CacheEvict(value = "movieDetail", key = "#id")
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie", "id", id);
        }
        movieRepository.deleteById(id);
        log.info("Deleted movie id={}", id);
    }

    @Transactional(readOnly = true)
    @Cacheable("topRatedMovies")
    public List<MovieDto.MovieSummary> getTopRated(int limit) {
        return movieRepository.findTopRated(PageRequest.of(0, limit))
                .stream().map(m -> toMovieSummary(m, null)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MovieDto.MovieSummary> getRecentlyAdded(int limit) {
        return movieRepository.findRecentlyAdded(PageRequest.of(0, limit))
                .stream().map(m -> toMovieSummary(m, null)).collect(Collectors.toList());
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Specification<Movie> buildMovieSpec(MovieDto.MovieFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.getQuery() != null && !filter.getQuery().isBlank()) {
                String q = "%" + filter.getQuery().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), q),
                        cb.like(cb.lower(root.get("originalTitle")), q),
                        cb.like(cb.lower(root.get("director")), q)
                ));
            }
            if (filter.getGenreIds() != null && !filter.getGenreIds().isEmpty()) {
                root.join("genres").get("id").in(filter.getGenreIds());
                predicates.add(root.join("genres").get("id").in(filter.getGenreIds()));
            }
            if (filter.getYearFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("releaseYear"), filter.getYearFrom()));
            }
            if (filter.getYearTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("releaseYear"), filter.getYearTo()));
            }
            if (filter.getMinRating() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), filter.getMinRating()));
            }
            if (filter.getMinVotes() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalRatings"), filter.getMinVotes()));
            }
            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort buildSort(String sortBy, String sortDir) {
        String field = switch (sortBy != null ? sortBy : "averageRating") {
            case "title" -> "title";
            case "year" -> "releaseYear";
            case "rating" -> "averageRating";
            case "votes" -> "totalRatings";
            case "newest" -> "createdAt";
            default -> "averageRating";
        };
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }

    public MovieDto.MovieSummary toMovieSummary(Movie movie, Long userId) {
        String watchStatus = null;
        if (userId != null) {
            watchStatus = watchlistEntryRepository.findByUserIdAndMovieId(userId, movie.getId())
                    .map(we -> we.getStatus().name()).orElse(null);
        }
        return MovieDto.MovieSummary.builder()
                .id(movie.getId()).title(movie.getTitle()).originalTitle(movie.getOriginalTitle())
                .posterUrl(movie.getPosterUrl()).releaseYear(movie.getReleaseYear())
                .averageRating(movie.getAverageRating()).totalRatings(movie.getTotalRatings())
                .status(movie.getStatus()).director(movie.getDirector())
                .genres(movie.getGenres().stream().map(this::toGenreDto).collect(Collectors.toList()))
                .userWatchStatus(watchStatus)
                .build();
    }

    public GenreDto toGenreDto(Genre genre) {
        return GenreDto.builder().id(genre.getId()).name(genre.getName())
                .nameRu(genre.getNameRu()).emoji(genre.getEmoji()).color(genre.getColor()).build();
    }

    private CastMemberDto toCastMemberDto(CastMember c) {
        return CastMemberDto.builder().id(c.getId()).personName(c.getPersonName())
                .characterName(c.getCharacterName()).castRole(c.getCastRole())
                .photoUrl(c.getPhotoUrl()).orderIndex(c.getOrderIndex()).build();
    }

    public ReviewDto.ReviewSummary toReviewSummary(com.cinetrack.entity.Review r) {
        UserDto.UserSummary user = UserDto.UserSummary.builder()
                .id(r.getUser().getId()).username(r.getUser().getUsername())
                .displayName(r.getUser().getDisplayName()).avatarUrl(r.getUser().getAvatarUrl()).build();
        String preview = r.getContent() != null && r.getContent().length() > 200
                ? r.getContent().substring(0, 200) + "..." : r.getContent();
        return ReviewDto.ReviewSummary.builder()
                .id(r.getId()).user(user).rating(r.getRating()).title(r.getTitle())
                .contentPreview(preview).containsSpoilers(r.isContainsSpoilers())
                .likesCount(r.getLikesCount()).status(r.getStatus()).createdAt(r.getCreatedAt()).build();
    }

    public ReviewDto.ReviewDetail toReviewDetail(com.cinetrack.entity.Review r, Long currentUserId) {
        UserDto.UserSummary user = UserDto.UserSummary.builder()
                .id(r.getUser().getId()).username(r.getUser().getUsername())
                .displayName(r.getUser().getDisplayName()).avatarUrl(r.getUser().getAvatarUrl()).build();
        boolean likedByCurrentUser = currentUserId != null &&
                r.getLikes().stream().anyMatch(u -> u.getId().equals(currentUserId));
        return ReviewDto.ReviewDetail.builder()
                .id(r.getId()).user(user).rating(r.getRating()).title(r.getTitle())
                .content(r.getContent()).containsSpoilers(r.isContainsSpoilers())
                .likesCount(r.getLikesCount()).likedByCurrentUser(likedByCurrentUser)
                .status(r.getStatus()).createdAt(r.getCreatedAt()).updatedAt(r.getUpdatedAt()).build();
    }

    private MovieDto.RatingDistribution buildRatingDistribution(List<Object[]> raw) {
        Map<Integer, Long> map = new HashMap<>();
        for (Object[] row : raw) {
            map.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
        }
        return MovieDto.RatingDistribution.builder()
                .rating1(map.getOrDefault(1, 0L)).rating2(map.getOrDefault(2, 0L))
                .rating3(map.getOrDefault(3, 0L)).rating4(map.getOrDefault(4, 0L))
                .rating5(map.getOrDefault(5, 0L)).rating6(map.getOrDefault(6, 0L))
                .rating7(map.getOrDefault(7, 0L)).rating8(map.getOrDefault(8, 0L))
                .rating9(map.getOrDefault(9, 0L)).rating10(map.getOrDefault(10, 0L)).build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal up) {
            return up.getId();
        }
        return null;
    }
}