package in.stonedelivery.product;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MovieDataInitializer implements CommandLineRunner {

    private final MovieRepository movieRepository;

    public MovieDataInitializer(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        // Do not create duplicate movie records
        if (movieRepository.count() > 0) {
            System.out.println("Existing movie data preserved.");
            return;
        }

        Movie movie1 = new Movie();

        movie1.setTitle("HEMANTH Action");
        movie1.setDescription(
                "A high-energy Telugu action movie with powerful scenes and an exciting story."
        );
        movie1.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=HEMANTH+Action"
        );
        movie1.setTrailerUrl("https://www.youtube.com/");
        movie1.setLanguage("Telugu");
        movie1.setGenre("Action");
        movie1.setCertificate("UA");
        movie1.setDurationMinutes(145);
        movie1.setRating(4.5);
        movie1.setCity("Tirupati");
        movie1.setTheatre("HEMANTH Cinemas");
        movie1.setScreen("Screen 1");

        movie1.setShowTimes(Arrays.asList(
                "10:00 AM",
                "01:00 PM",
                "04:00 PM",
                "07:00 PM",
                "10:00 PM"
        ));

        movie1.setTicketPrice(180);
        movie1.setActive(true);
        movie1.setFeatured(true);


        Movie movie2 = new Movie();

        movie2.setTitle("Village Story");
        movie2.setDescription(
                "A family drama based on village life, relationships and emotions."
        );
        movie2.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Village+Story"
        );
        movie2.setTrailerUrl("https://www.youtube.com/");
        movie2.setLanguage("Telugu");
        movie2.setGenre("Drama");
        movie2.setCertificate("U");
        movie2.setDurationMinutes(135);
        movie2.setRating(4.2);
        movie2.setCity("Tirupati");
        movie2.setTheatre("CityPlex Tirupati");
        movie2.setScreen("Screen 2");

        movie2.setShowTimes(Arrays.asList(
                "09:30 AM",
                "12:30 PM",
                "03:30 PM",
                "06:30 PM",
                "09:30 PM"
        ));

        movie2.setTicketPrice(160);
        movie2.setActive(true);
        movie2.setFeatured(true);


        Movie movie3 = new Movie();

        movie3.setTitle("The Last Journey");
        movie3.setDescription(
                "An English adventure movie about friendship, courage and one final journey."
        );
        movie3.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=The+Last+Journey"
        );
        movie3.setTrailerUrl("https://www.youtube.com/");
        movie3.setLanguage("English");
        movie3.setGenre("Adventure");
        movie3.setCertificate("UA");
        movie3.setDurationMinutes(150);
        movie3.setRating(4.3);
        movie3.setCity("Chennai");
        movie3.setTheatre("Metro Cinemas Chennai");
        movie3.setScreen("Screen 3");

        movie3.setShowTimes(Arrays.asList(
                "10:00 AM",
                "01:30 PM",
                "05:00 PM",
                "08:30 PM"
        ));

        movie3.setTicketPrice(220);
        movie3.setActive(true);
        movie3.setFeatured(false);


        Movie movie4 = new Movie();

        movie4.setTitle("Laugh Out Loud");
        movie4.setDescription(
                "A Hindi comedy movie filled with family entertainment and laughter."
        );
        movie4.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Laugh+Out+Loud"
        );
        movie4.setTrailerUrl("https://www.youtube.com/");
        movie4.setLanguage("Hindi");
        movie4.setGenre("Comedy");
        movie4.setCertificate("U");
        movie4.setDurationMinutes(130);
        movie4.setRating(4.1);
        movie4.setCity("Bengaluru");
        movie4.setTheatre("CityPlex Bengaluru");
        movie4.setScreen("Screen 4");

        movie4.setShowTimes(Arrays.asList(
                "10:30 AM",
                "01:30 PM",
                "04:30 PM",
                "07:30 PM",
                "10:30 PM"
        ));

        movie4.setTicketPrice(200);
        movie4.setActive(true);
        movie4.setFeatured(false);


        Movie movie5 = new Movie();

        movie5.setTitle("Future World");
        movie5.setDescription(
                "A science-fiction adventure set in a futuristic world."
        );
        movie5.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Future+World"
        );
        movie5.setTrailerUrl("https://www.youtube.com/");
        movie5.setLanguage("English");
        movie5.setGenre("Sci-Fi");
        movie5.setCertificate("UA");
        movie5.setDurationMinutes(155);
        movie5.setRating(4.6);
        movie5.setCity("Hyderabad");
        movie5.setTheatre("Future Cinemas Hyderabad");
        movie5.setScreen("Screen 5");

        movie5.setShowTimes(Arrays.asList(
                "09:00 AM",
                "12:30 PM",
                "04:00 PM",
                "07:30 PM",
                "11:00 PM"
        ));

        movie5.setTicketPrice(250);
        movie5.setActive(true);
        movie5.setFeatured(true);


        Movie movie6 = new Movie();

        movie6.setTitle("Love Forever");
        movie6.setDescription(
                "A Telugu romantic story about love, family and relationships."
        );
        movie6.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Love+Forever"
        );
        movie6.setTrailerUrl("https://www.youtube.com/");
        movie6.setLanguage("Telugu");
        movie6.setGenre("Romance");
        movie6.setCertificate("UA");
        movie6.setDurationMinutes(140);
        movie6.setRating(4.4);
        movie6.setCity("Vijayawada");
        movie6.setTheatre("HEMANTH Cinemas Vijayawada");
        movie6.setScreen("Screen 1");

        movie6.setShowTimes(Arrays.asList(
                "10:00 AM",
                "01:00 PM",
                "04:00 PM",
                "07:00 PM",
                "10:00 PM"
        ));

        movie6.setTicketPrice(190);
        movie6.setActive(true);
        movie6.setFeatured(false);


        Movie movie7 = new Movie();

        movie7.setTitle("Action Force");
        movie7.setDescription(
                "A Telugu action entertainer with an exciting mission and powerful characters."
        );
        movie7.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Action+Force"
        );
        movie7.setTrailerUrl("https://www.youtube.com/");
        movie7.setLanguage("Telugu");
        movie7.setGenre("Action");
        movie7.setCertificate("UA");
        movie7.setDurationMinutes(148);
        movie7.setRating(4.3);
        movie7.setCity("Visakhapatnam");
        movie7.setTheatre("Coastal Cinemas Visakhapatnam");
        movie7.setScreen("Screen 2");

        movie7.setShowTimes(Arrays.asList(
                "10:00 AM",
                "01:00 PM",
                "04:00 PM",
                "07:00 PM",
                "10:00 PM"
        ));

        movie7.setTicketPrice(200);
        movie7.setActive(true);
        movie7.setFeatured(false);


        Movie movie8 = new Movie();

        movie8.setTitle("Mumbai Dreams");
        movie8.setDescription(
                "A Hindi drama about ambition, friendship and life in Mumbai."
        );
        movie8.setPosterUrl(
                "https://via.placeholder.com/600x900.png?text=Mumbai+Dreams"
        );
        movie8.setTrailerUrl("https://www.youtube.com/");
        movie8.setLanguage("Hindi");
        movie8.setGenre("Drama");
        movie8.setCertificate("UA");
        movie8.setDurationMinutes(142);
        movie8.setRating(4.2);
        movie8.setCity("Mumbai");
        movie8.setTheatre("Metro Cinemas Mumbai");
        movie8.setScreen("Screen 3");

        movie8.setShowTimes(Arrays.asList(
                "09:30 AM",
                "12:30 PM",
                "03:30 PM",
                "06:30 PM",
                "09:30 PM"
        ));

        movie8.setTicketPrice(280);
        movie8.setActive(true);
        movie8.setFeatured(false);


        movieRepository.saveAll(Arrays.asList(
                movie1,
                movie2,
                movie3,
                movie4,
                movie5,
                movie6,
                movie7,
                movie8
        ));

        System.out.println("Movie data initialization completed.");
    }
}