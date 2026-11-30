
package in.stonedelivery.product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/movies/live")
public class TmdbMovieController {

    private final RestClient restClient;
    private final String apiKey;
    private final String imageBaseUrl;

    public TmdbMovieController(
            @Value("${app.movies.tmdb.base-url:https://api.themoviedb.org/3}")
            String baseUrl,

            @Value("${app.movies.tmdb.api-key:}")
            String apiKey,

            @Value("${app.movies.tmdb.image-base-url:https://image.tmdb.org/t/p/w500}")
            String imageBaseUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.imageBaseUrl = imageBaseUrl;
    }

    @GetMapping
    public Map<String, Object> getMovies(

            @RequestParam(defaultValue = "en")
            String language,

            @RequestParam(defaultValue = "1")
            int page,

            @RequestParam(defaultValue = "popular")
            String category) {

        // Check TMDB API key
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "TMDB API key is missing. Configure TMDB_API_KEY in Eclipse."
            );
        }

        // Validate page
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be between 1 and 500."
            );
        }

        // Convert language
        String languageCode = getLanguageCode(language);

        // Select movie category
        String sortBy = getSortBy(category);

        try {

            // Call TMDB Discover Movies API
            Map<?, ?> tmdbResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/discover/movie")
                            .queryParam("api_key", apiKey)
                            .queryParam("with_original_language", languageCode)
                            .queryParam("sort_by", sortBy)
                            .queryParam("include_adult", false)
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .body(Map.class);

            if (tmdbResponse == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "TMDB returned an empty response."
                );
            }

            // Copy response into a modifiable map
            Map<String, Object> response = new LinkedHashMap<>();

            tmdbResponse.forEach((key, value) ->
                    response.put(String.valueOf(key), value)
            );

            // Format movie posters and backdrops
            Object rawResults = response.get("results");

            List<Map<String, Object>> formattedMovies =
                    new ArrayList<>();

            if (rawResults instanceof List<?> results) {

                for (Object item : results) {

                    if (item instanceof Map<?, ?> rawMovie) {

                        Map<String, Object> movie =
                                new LinkedHashMap<>();

                        rawMovie.forEach((key, value) ->
                                movie.put(String.valueOf(key), value)
                        );

                        formatMovie(movie);

                        formattedMovies.add(movie);
                    }
                }
            }

            response.put("results", formattedMovies);
            response.put("source", "TMDB");

            return response;

        } catch (RestClientResponseException exception) {

            System.err.println(
                    "TMDB HTTP error: " + exception.getStatusCode()
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "TMDB returned HTTP "
                            + exception.getStatusCode().value()
                            + ". Check your TMDB API key and API access."
            );

        } catch (ResponseStatusException exception) {

            throw exception;

        } catch (Exception exception) {

            exception.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to connect to TMDB. Check internet connection and TMDB configuration."
            );
        }
    }

    // Language support
    private String getLanguageCode(String language) {

        if (language == null || language.isBlank()) {
            return "en";
        }

        switch (language.toLowerCase(Locale.ROOT).trim()) {

            case "te":
            case "telugu":
                return "te";

            case "ta":
            case "tamil":
                return "ta";

            case "kn":
            case "kannada":
                return "kn";

            case "ml":
            case "malayalam":
                return "ml";

            case "hi":
            case "hindi":
                return "hi";

            case "en":
            case "english":
            case "hollywood":
                return "en";

            default:
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unsupported language. Use te, ta, kn, ml, hi or en."
                );
        }
    }

    // Movie category support
    private String getSortBy(String category) {

        if (category == null) {
            return "popularity.desc";
        }

        switch (category.toLowerCase(Locale.ROOT).trim()) {

            case "upcoming":
                return "primary_release_date.asc";

            case "top_rated":
            case "top-rated":
                return "vote_average.desc";

            case "now_playing":
            case "now-playing":
            case "popular":
            default:
                return "popularity.desc";
        }
    }

    // Real TMDB poster and backdrop URLs
    private void formatMovie(Map<String, Object> movie) {

        Object posterPath = movie.get("poster_path");
        Object backdropPath = movie.get("backdrop_path");

        movie.put(
                "posterUrl",
                posterPath == null
                        ? null
                        : imageBaseUrl + posterPath
        );

        movie.put(
                "backdropUrl",
                backdropPath == null
                        ? null
                        : "https://image.tmdb.org/t/p/w1280" + backdropPath
        );

        movie.put("source", "TMDB");
    }
}
