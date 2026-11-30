
package in.stonedelivery.product;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class MovieShowDataInitializer implements CommandLineRunner {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private static final Set<String> MOVIES_TO_DELETE = Set.of(
            "hemanth action",
            "village story",
            "the last journey"
    );

    private final MovieRepository movieRepository;
    private final MovieShowRepository movieShowRepository;
    private final MovieBookingRepository movieBookingRepository;

    public MovieShowDataInitializer(
            MovieRepository movieRepository,
            MovieShowRepository movieShowRepository,
            MovieBookingRepository movieBookingRepository) {

        this.movieRepository = movieRepository;
        this.movieShowRepository = movieShowRepository;
        this.movieBookingRepository = movieBookingRepository;
    }

    @Override
    public void run(String... args) {

        // STEP 1: Find the three movies that must be removed.
        List<Movie> moviesToDelete = movieRepository.findAll()
                .stream()
                .filter(movie -> movie.getTitle() != null)
                .filter(movie -> MOVIES_TO_DELETE.contains(
                        movie.getTitle().trim().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());

        // STEP 2: Collect their database IDs.
        Set<String> movieIdsToDelete = moviesToDelete.stream()
                .map(Movie::getId)
                .collect(Collectors.toSet());

        // STEP 3: Delete all shows linked to those movies.
        List<MovieShow> showsToDelete = movieShowRepository.findAll()
                .stream()
                .filter(show ->
                        movieIdsToDelete.contains(show.getMovieId())
                        || (show.getMovieTitle() != null
                        && MOVIES_TO_DELETE.contains(
                                show.getMovieTitle().trim()
                                        .toLowerCase(Locale.ROOT))))
                .collect(Collectors.toList());

        if (!showsToDelete.isEmpty()) {
            movieShowRepository.deleteAll(showsToDelete);
        }

        // STEP 4: Delete the three movie records.
        if (!moviesToDelete.isEmpty()) {
            movieRepository.deleteAll(moviesToDelete);
        }

        System.out.println(
                "Deleted movies: " + moviesToDelete.size()
                + ", associated shows: " + showsToDelete.size()
        );

        // STEP 5: Remove expired shows without bookings.
        LocalDate today = LocalDate.now();

        List<MovieShow> existingShows = movieShowRepository.findAll();

        for (MovieShow existing : existingShows) {
            if (existing.getShowDate() != null
                    && existing.getShowDate().isBefore(today)
                    && movieBookingRepository
                            .findByShowId(existing.getId()).isEmpty()) {

                movieShowRepository.delete(existing);
            }
        }

        // STEP 6: Remember existing shows to avoid duplicates.
        Set<String> existingKeys = new HashSet<>();

        for (MovieShow show : movieShowRepository.findAll()) {
            existingKeys.add(createKey(
                    show.getMovieId(),
                    show.getCity(),
                    show.getTheatre(),
                    show.getScreen(),
                    show.getShowDate(),
                    show.getShowTime()
            ));
        }

        // STEP 7: Generate shows only for the remaining movies.
        List<Movie> remainingMovies = movieRepository.findAll();

        List<MovieShow> newShows = new ArrayList<>();

        for (Movie movie : remainingMovies) {

            if (movie == null || movie.getShowTimes() == null) {
                continue;
            }

            for (int day = 0; day < 7; day++) {

                LocalDate showDate = today.plusDays(day);

                for (String timeText : movie.getShowTimes()) {

                    if (timeText == null || timeText.isBlank()) {
                        continue;
                    }

                    String formattedTime;

                    try {
                        LocalTime time = LocalTime.parse(
                                timeText.trim(), TIME_FORMAT);

                        formattedTime = time.format(TIME_FORMAT);

                    } catch (Exception e) {
                        System.out.println(
                                "Invalid showtime skipped: " + timeText);
                        continue;
                    }

                    String key = createKey(
                            movie.getId(),
                            movie.getCity(),
                            movie.getTheatre(),
                            movie.getScreen(),
                            showDate,
                            formattedTime
                    );

                    if (!existingKeys.add(key)) {
                        continue;
                    }

                    MovieShow show = new MovieShow();

                    show.setMovieId(movie.getId());
                    show.setMovieTitle(movie.getTitle());
                    show.setCity(movie.getCity());
                    show.setTheatre(movie.getTheatre());
                    show.setScreen(movie.getScreen());
                    show.setShowDate(showDate);
                    show.setShowTime(formattedTime);
                    show.setTicketPricePaise(
                            movie.getTicketPricePaise());
                    show.setSeatRows(10);
                    show.setSeatsPerRow(10);
                    show.setActive(true);
                    show.setBookedSeats(new ArrayList<>());

                    newShows.add(show);
                }
            }
        }

        if (!newShows.isEmpty()) {
            movieShowRepository.saveAll(newShows);
        }

        System.out.println(
                "Movie show initialization completed. "
                + "Remaining movies: " + remainingMovies.size()
                + ", new shows created: " + newShows.size()
        );
    }

    private String createKey(
            String movieId,
            String city,
            String theatre,
            String screen,
            LocalDate date,
            String time) {

        return String.join("|",
                safe(movieId),
                safe(city),
                safe(theatre),
                safe(screen),
                date == null ? "" : date.toString(),
                safe(time)
        );
    }

    private String safe(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }
}
