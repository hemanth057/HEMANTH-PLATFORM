
package in.stonedelivery.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movie-shows")
public class MovieShowController {

    private final MovieShowRepository movieShowRepository;
    private final MovieRepository movieRepository;

    public MovieShowController(
            MovieShowRepository movieShowRepository,
            MovieRepository movieRepository) {
        this.movieShowRepository = movieShowRepository;
        this.movieRepository = movieRepository;
    }

    @GetMapping
    public ResponseEntity<?> getMovieShows(
            @RequestParam(required = false) String movieId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String movieTitle) {

        try {
            LocalDate selectedDate = (date == null || date.isBlank())
                    ? LocalDate.now()
                    : LocalDate.parse(date.trim());

            String selectedCity =
                    (city == null || city.isBlank()
                    || "All Cities".equalsIgnoreCase(city))
                    ? "Bengaluru"
                    : city.trim();

            List<MovieShow> shows =
                    movieShowRepository.findByActiveTrue();

            if (movieId != null && !movieId.isBlank()) {

                String selectedId = movieId.trim();

                shows = shows.stream()
                        .filter(s -> selectedId.equals(s.getMovieId())
                                && selectedCity.equalsIgnoreCase(s.getCity())
                                && selectedDate.equals(s.getShowDate()))
                        .toList();

                if (shows.isEmpty()) {

                    String title = movieTitle;

                    Movie movie = movieRepository.findById(selectedId)
                            .orElse(null);

                    if (movie != null) {
                        title = movie.getTitle();
                    }

                    if (title == null || title.isBlank()) {
                        title = "Selected Movie";
                    }

                    shows = createDemoShows(
                            selectedId, title,
                            selectedCity, selectedDate);
                }
            } else {
                shows = shows.stream()
                        .filter(s -> selectedCity.equalsIgnoreCase(s.getCity())
                                && selectedDate.equals(s.getShowDate()))
                        .toList();
            }

            return ResponseEntity.ok(shows);

        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body("Unable to load movie shows. Check movie ID and date.");
        }
    }

    private List<MovieShow> createDemoShows(
            String movieId,
            String movieTitle,
            String city,
            LocalDate date) {

        List<MovieShow> result = new ArrayList<>();

        String[] theatres = {
                "HEMANTH Cinemas",
                "PVR Cinemas",
                "INOX",
                "Cinepolis"
        };

        String[] times = {
                "09:30 AM",
                "12:30 PM",
                "04:00 PM",
                "07:30 PM"
        };

        for (int i = 0; i < times.length; i++) {

            MovieShow show = new MovieShow();

            show.setMovieId(movieId);
            show.setMovieTitle(movieTitle);
            show.setCity(city);
            show.setTheatre(theatres[i]);
            show.setScreen("Screen " + (i + 1));
            show.setShowDate(date);
            show.setShowTime(times[i]);
            show.setTicketPrice(220.0);
            show.setSeatRows(10);
            show.setSeatsPerRow(10);
            show.setActive(true);
            show.setBookedSeats(new ArrayList<>());

            result.add(movieShowRepository.save(show));
        }

        return result;
    }
}
