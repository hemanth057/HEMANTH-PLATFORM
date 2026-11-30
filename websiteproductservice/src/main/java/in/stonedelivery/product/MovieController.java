
package in.stonedelivery.product;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieRepository movieRepository;

    public MovieController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // GET ALL ACTIVE MOVIES
    @GetMapping
    public ResponseEntity<List<Movie>> getMovies() {
        return ResponseEntity.ok(
                movieRepository.findByActiveTrue()
        );
    }

    // GET FEATURED MOVIES
    @GetMapping("/featured")
    public ResponseEntity<List<Movie>> getFeaturedMovies() {
        return ResponseEntity.ok(
                movieRepository.findByActiveTrueAndFeaturedTrue()
        );
    }

    // GET MOVIE BY LOCAL DATABASE ID
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovie(
            @PathVariable String id) {

        return movieRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // SEARCH MOVIES
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMovies(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String city,
            @RequestParam(required = false, defaultValue = "") String language,
            @RequestParam(required = false, defaultValue = "") String genre) {

        String search = normalize(keyword);
        String citySearch = normalize(city);
        String languageSearch = normalize(language);
        String genreSearch = normalize(genre);

        List<Movie> result = movieRepository.findByActiveTrue()
                .stream()
                .filter(movie ->
                        search.isEmpty()
                        || contains(movie.getTitle(), search)
                        || contains(movie.getDescription(), search)
                        || contains(movie.getGenre(), search)
                        || contains(movie.getLanguage(), search)
                        || contains(movie.getTheatre(), search)
                        || contains(movie.getCity(), search))
                .filter(movie ->
                        citySearch.isEmpty()
                        || contains(movie.getCity(), citySearch))
                .filter(movie ->
                        languageSearch.isEmpty()
                        || contains(movie.getLanguage(), languageSearch))
                .filter(movie ->
                        genreSearch.isEmpty()
                        || contains(movie.getGenre(), genreSearch))
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // GET MOVIES BY CITY
    @GetMapping("/city/{city}")
    public ResponseEntity<List<Movie>> getMoviesByCity(
            @PathVariable String city) {

        return ResponseEntity.ok(
                movieRepository.findByActiveTrueAndCityIgnoreCase(city)
        );
    }

    // GET MOVIES BY GENRE
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> getMoviesByGenre(
            @PathVariable String genre) {

        return ResponseEntity.ok(
                movieRepository.findByActiveTrueAndGenreIgnoreCase(genre)
        );
    }

    // GET MOVIES BY LANGUAGE
    @GetMapping("/language/{language}")
    public ResponseEntity<List<Movie>> getMoviesByLanguage(
            @PathVariable String language) {

        return ResponseEntity.ok(
                movieRepository.findByActiveTrueAndLanguageIgnoreCase(language)
        );
    }

    // CREATE MOVIE
    @PostMapping
    public ResponseEntity<Movie> createMovie(
            @RequestBody Movie movie) {

        movie.setId(null);

        Instant now = Instant.now();

        movie.setCreatedAt(now);
        movie.setUpdatedAt(now);

        if (movie.getShowTimes() == null) {
            movie.setShowTimes(new ArrayList<>());
        }

        Movie saved = movieRepository.save(movie);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // UPDATE MOVIE
    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(
            @PathVariable String id,
            @RequestBody Movie incoming) {

        return movieRepository.findById(id)
                .map(existing -> {

                    existing.setTitle(incoming.getTitle());
                    existing.setDescription(incoming.getDescription());
                    existing.setPosterUrl(incoming.getPosterUrl());
                    existing.setTrailerUrl(incoming.getTrailerUrl());
                    existing.setLanguage(incoming.getLanguage());
                    existing.setGenre(incoming.getGenre());
                    existing.setCertificate(incoming.getCertificate());
                    existing.setDurationMinutes(incoming.getDurationMinutes());
                    existing.setRating(incoming.getRating());
                    existing.setCity(incoming.getCity());
                    existing.setTheatre(incoming.getTheatre());
                    existing.setScreen(incoming.getScreen());
                    existing.setShowDate(incoming.getShowDate());

                    existing.setShowTimes(
                            incoming.getShowTimes() == null
                                    ? new ArrayList<>()
                                    : incoming.getShowTimes()
                    );

                    existing.setTicketPricePaise(
                            incoming.getTicketPricePaise()
                    );

                    existing.setActive(incoming.isActive());
                    existing.setFeatured(incoming.isFeatured());
                    existing.setUpdatedAt(Instant.now());

                    Movie saved = movieRepository.save(existing);

                    return ResponseEntity.ok(saved);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE MOVIE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(
            @PathVariable String id) {

        if (!movieRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        movieRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // HELPER METHODS
    private String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean contains(String value, String search) {
        if (value == null || search == null || search.isEmpty()) {
            return false;
        }

        return value.toLowerCase(Locale.ROOT).contains(search);
    }
}
