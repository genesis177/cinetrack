package com.cinetrack.service;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.ReviewDto;
import com.cinetrack.entity.Movie;
import com.cinetrack.entity.Review;
import com.cinetrack.entity.User;
import com.cinetrack.exception.ConflictException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.exception.UnauthorizedException;
import com.cinetrack.repository.MovieRepository;
import com.cinetrack.repository.ReviewRepository;
import com.cinetrack.repository.UserRepository;
import com.cinetrack.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final MovieService movieService;

    // ---------------- GET REVIEWS FOR MOVIE ----------------

    @Transactional(readOnly = true)
    public PagedResponse<ReviewDto.ReviewSummary> getReviewsForMovie(
            Long movieId, int page, int size, Authentication auth) {

        Page<Review> reviews = reviewRepository
                .findByMovieIdAndStatusOrderByCreatedAtDesc(
                        movieId,
                        Review.ReviewStatus.PUBLISHED,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
                );

        Long currentUserId = extractUserId(auth);

        return PagedResponse.of(
                reviews.map(r -> movieService.toReviewSummary(r))
        );
    }

    // ---------------- GET REVIEWS BY USER (FIXED) ----------------

    @Transactional(readOnly = true)
    public PagedResponse<ReviewDto.ReviewDetail> getReviewsByUser(
            Long userId, int page, int size, Authentication auth) {

        Page<Review> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(
                userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        Long currentUserId = extractUserId(auth);

        return PagedResponse.of(
                reviews.map(r -> movieService.toReviewDetail(r, currentUserId))
        );
    }

    // ---------------- CREATE REVIEW ----------------

    @Transactional
    public ReviewDto.ReviewDetail createReview(
            ReviewDto.CreateReviewRequest request,
            Authentication auth) {

        Long userId = requireUser(auth);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie", "id", request.getMovieId()));

        if (reviewRepository.existsByUserIdAndMovieId(userId, movie.getId())) {
            throw new ConflictException("Review already exists");
        }

        Review review = Review.builder()
                .user(user)
                .movie(movie)
                .rating(request.getRating())
                .title(request.getTitle())
                .content(request.getContent())
                .containsSpoilers(request.isContainsSpoilers())
                .status(Review.ReviewStatus.PUBLISHED)
                .build();

        review = reviewRepository.save(review);

        movie.updateRating(request.getRating(), true);
        movie.setTotalReviews(movie.getTotalReviews() + 1);
        movieRepository.save(movie);

        return movieService.toReviewDetail(review, userId);
    }

    // ---------------- UPDATE REVIEW (FIXED SIGNATURE) ----------------

    @Transactional
    public ReviewDto.ReviewDetail updateReview(
            Long reviewId,
            ReviewDto.UpdateReviewRequest request,
            Authentication auth) {

        Long userId = requireUser(auth);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own reviews");
        }

        if (request.getRating() != null && !request.getRating().equals(review.getRating())) {
            review.getMovie().recalculateRating(review.getRating(), request.getRating());
            movieRepository.save(review.getMovie());
            review.setRating(request.getRating());
        }

        if (request.getTitle() != null) review.setTitle(request.getTitle());
        if (request.getContent() != null) review.setContent(request.getContent());
        if (request.getContainsSpoilers() != null)
            review.setContainsSpoilers(request.getContainsSpoilers());

        review = reviewRepository.save(review);

        return movieService.toReviewDetail(review, userId);
    }

    // ---------------- DELETE REVIEW ----------------

    @Transactional
    public void deleteReview(Long reviewId, Authentication auth) {

        Long userId = requireUser(auth);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Not allowed");
        }

        reviewRepository.delete(review);
    }

    // ---------------- TOGGLE LIKE (FIXED) ----------------

    @Transactional
    public ReviewDto.ReviewDetail toggleLike(Long reviewId, Authentication auth) {

        Long userId = requireUser(auth);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        boolean liked = review.getLikes().stream()
                .anyMatch(u -> u.getId().equals(userId));

        if (liked) {
            review.getLikes().removeIf(u -> u.getId().equals(userId));
            review.setLikesCount(review.getLikesCount() - 1);
        } else {
            review.getLikes().add(user);
            review.setLikesCount(review.getLikesCount() + 1);
        }

        review = reviewRepository.save(review);

        return movieService.toReviewDetail(review, userId);
    }

    // ---------------- HELPERS ----------------

    private Long requireUser(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw new UnauthorizedException("Authentication required");
        }
        return up.getId();
    }

    private Long extractUserId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal up) {
            return up.getId();
        }
        return null;
    }
}