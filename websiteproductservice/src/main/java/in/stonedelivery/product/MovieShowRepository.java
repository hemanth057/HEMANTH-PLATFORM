package in.stonedelivery.product;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MovieShowRepository
        extends MongoRepository<MovieShow, String> {

    List<MovieShow> findByActiveTrue();

    List<MovieShow> findByShowDateGreaterThanEqual(LocalDate showDate);

    List<MovieShow> findByMovieIdIn(java.util.Set<String> movieIds);

    List<MovieShow> findByShowDateGreaterThanEqual(LocalDate showDate);

    List<MovieShow> findByMovieIdIn(java.util.Set<String> movieIds);

    List<MovieShow> findByActiveTrueAndMovieId(
            String movieId);

    List<MovieShow> findByActiveTrueAndCityIgnoreCase(
            String city);

    List<MovieShow> findByActiveTrueAndMovieIdAndCityIgnoreCase(
            String movieId,
            String city);

    List<MovieShow> findByActiveTrueAndMovieIdAndCityIgnoreCaseAndShowDate(
            String movieId,
            String city,
            LocalDate showDate);
}