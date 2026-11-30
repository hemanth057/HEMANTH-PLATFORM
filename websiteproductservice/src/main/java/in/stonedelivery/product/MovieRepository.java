
package in.stonedelivery.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MovieRepository
        extends MongoRepository<Movie, String> {

    List<Movie> findByActiveTrue();

    List<Movie> findByActiveTrueAndFeaturedTrue();

    List<Movie> findByActiveTrueAndCityIgnoreCase(String city);

    List<Movie> findByActiveTrueAndGenreIgnoreCase(String genre);

    List<Movie> findByActiveTrueAndLanguageIgnoreCase(String language);

    Optional<Movie> findByTmdbId(String tmdbId);

    Optional<Movie> findByTitleIgnoreCase(String title);
}
