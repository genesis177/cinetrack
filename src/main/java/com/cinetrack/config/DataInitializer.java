package com.cinetrack.config;

import com.cinetrack.entity.*;
import com.cinetrack.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (genreRepository.count() == 0) {
            initGenres();
        }
        if (userRepository.count() == 0) {
            initUsers();
        }
        if (movieRepository.count() == 0) {
            initMovies();
        }
        log.info("CineTrack data initialization complete.");
    }

    private void initGenres() {
        List<Genre> genres = List.of(
                Genre.builder().name("Action").nameRu("Боевик").emoji("💥").color("#E74C3C").build(),
                Genre.builder().name("Drama").nameRu("Драма").emoji("🎭").color("#8E44AD").build(),
                Genre.builder().name("Comedy").nameRu("Комедия").emoji("😂").color("#F39C12").build(),
                Genre.builder().name("Thriller").nameRu("Триллер").emoji("😱").color("#2C3E50").build(),
                Genre.builder().name("Sci-Fi").nameRu("Фантастика").emoji("🚀").color("#2980B9").build(),
                Genre.builder().name("Horror").nameRu("Ужасы").emoji("👻").color("#1A1A2E").build(),
                Genre.builder().name("Romance").nameRu("Романтика").emoji("❤️").color("#E91E63").build(),
                Genre.builder().name("Animation").nameRu("Анимация").emoji("🎨").color("#27AE60").build(),
                Genre.builder().name("Documentary").nameRu("Документальный").emoji("🎬").color("#7F8C8D").build(),
                Genre.builder().name("Fantasy").nameRu("Фэнтези").emoji("🧙").color("#6C5CE7").build(),
                Genre.builder().name("Crime").nameRu("Криминал").emoji("🔫").color("#34495E").build(),
                Genre.builder().name("Biography").nameRu("Биография").emoji("📖").color("#D35400").build()
        );
        genreRepository.saveAll(genres);
        log.info("Genres initialized: {}", genres.size());
    }

    private void initUsers() {
        User admin = User.builder()
                .username("admin")
                .email("admin@cinetrack.com")
                .password(passwordEncoder.encode("admin123"))
                .displayName("CineTrack Admin")
                .bio("Platform administrator")
                .role(User.Role.ADMIN)
                .build();

        User demo = User.builder()
                .username("cinefan")
                .email("demo@cinetrack.com")
                .password(passwordEncoder.encode("demo123"))
                .displayName("Cinema Fan")
                .bio("Movie lover since 1995. Favourite genres: Drama, Sci-Fi.")
                .build();

        userRepository.saveAll(List.of(admin, demo));
        log.info("Users initialized.");
    }

    private void initMovies() {
        Genre action = genreRepository.findByNameIgnoreCase("Action").orElseThrow();
        Genre drama = genreRepository.findByNameIgnoreCase("Drama").orElseThrow();
        Genre scifi = genreRepository.findByNameIgnoreCase("Sci-Fi").orElseThrow();
        Genre crime = genreRepository.findByNameIgnoreCase("Crime").orElseThrow();
        Genre thriller = genreRepository.findByNameIgnoreCase("Thriller").orElseThrow();
        Genre fantasy = genreRepository.findByNameIgnoreCase("Fantasy").orElseThrow();

        List<Movie> movies = List.of(
                Movie.builder()
                        .title("The Shawshank Redemption")
                        .originalTitle("The Shawshank Redemption")
                        .overview("Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.")
                        .releaseYear(1994).releaseDate(LocalDate.of(1994, 9, 23))
                        .runtimeMinutes(142).language("en").country("USA")
                        .director("Frank Darabont").mpaaRating("R")
                        .averageRating(9.3).totalRatings(2500000).totalReviews(18000)
                        .genres(Set.of(drama, crime))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/8/81/ShawshankRedemptionMoviePoster.jpg")
                        .build(),
                Movie.builder()
                        .title("The Godfather")
                        .overview("The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.")
                        .releaseYear(1972).releaseDate(LocalDate.of(1972, 3, 24))
                        .runtimeMinutes(175).language("en").country("USA")
                        .director("Francis Ford Coppola").mpaaRating("R")
                        .averageRating(9.2).totalRatings(1900000).totalReviews(14000)
                        .genres(Set.of(drama, crime))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/1/1c/Godfather_ver1.jpg")
                        .build(),
                Movie.builder()
                        .title("Inception")
                        .overview("A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea.")
                        .releaseYear(2010).releaseDate(LocalDate.of(2010, 7, 16))
                        .runtimeMinutes(148).language("en").country("USA")
                        .director("Christopher Nolan").mpaaRating("PG-13")
                        .averageRating(8.8).totalRatings(2300000).totalReviews(16000)
                        .genres(Set.of(action, scifi, thriller))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/2/2e/Inception_%282010%29_theatrical_poster.jpg")
                        .build(),
                Movie.builder()
                        .title("Interstellar")
                        .overview("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.")
                        .releaseYear(2014).releaseDate(LocalDate.of(2014, 11, 7))
                        .runtimeMinutes(169).language("en").country("USA")
                        .director("Christopher Nolan").mpaaRating("PG-13")
                        .averageRating(8.7).totalRatings(1900000).totalReviews(13000)
                        .genres(Set.of(drama, scifi))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/b/bc/Interstellar_film_poster.jpg")
                        .build(),
                Movie.builder()
                        .title("The Dark Knight")
                        .overview("When the menace known as the Joker wreaks havoc and chaos on Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.")
                        .releaseYear(2008).releaseDate(LocalDate.of(2008, 7, 18))
                        .runtimeMinutes(152).language("en").country("USA")
                        .director("Christopher Nolan").mpaaRating("PG-13")
                        .averageRating(9.0).totalRatings(2700000).totalReviews(20000)
                        .genres(Set.of(action, drama, crime, thriller))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/8/8a/Dark_Knight.jpg")
                        .build(),
                Movie.builder()
                        .title("Schindler's List")
                        .overview("In German-occupied Poland during World War II, Oskar Schindler gradually becomes concerned for his Jewish workforce after witnessing their persecution by the Nazis.")
                        .releaseYear(1993).releaseDate(LocalDate.of(1993, 12, 15))
                        .runtimeMinutes(195).language("en").country("USA")
                        .director("Steven Spielberg").mpaaRating("R")
                        .averageRating(9.0).totalRatings(1400000).totalReviews(10000)
                        .genres(Set.of(drama))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/3/38/Schindler%27s_List_movie.jpg")
                        .build(),
                Movie.builder()
                        .title("The Lord of the Rings: The Return of the King")
                        .overview("Gandalf and Aragorn lead the World of Men against Sauron's army to draw his gaze from Frodo and Sam as they approach Mount Doom with the One Ring.")
                        .releaseYear(2003).releaseDate(LocalDate.of(2003, 12, 17))
                        .runtimeMinutes(201).language("en").country("New Zealand")
                        .director("Peter Jackson").mpaaRating("PG-13")
                        .averageRating(9.0).totalRatings(1900000).totalReviews(14000)
                        .genres(Set.of(action, drama, fantasy))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/2/2e/The_Lord_of_the_Rings_-_The_Return_of_the_King_%282003%29.jpg")
                        .build(),
                Movie.builder()
                        .title("Pulp Fiction")
                        .overview("The lives of two mob hitmen, a boxer, a gangster and his wife, and a pair of diner bandits intertwine in four tales of violence and redemption.")
                        .releaseYear(1994).releaseDate(LocalDate.of(1994, 10, 14))
                        .runtimeMinutes(154).language("en").country("USA")
                        .director("Quentin Tarantino").mpaaRating("R")
                        .averageRating(8.9).totalRatings(2100000).totalReviews(15000)
                        .genres(Set.of(drama, crime, thriller))
                        .posterUrl("https://upload.wikimedia.org/wikipedia/en/3/3b/Pulp_Fiction_%281994%29_poster.jpg")
                        .build()
        );
        movieRepository.saveAll(movies);
        log.info("Movies initialized: {}", movies.size());
    }
}