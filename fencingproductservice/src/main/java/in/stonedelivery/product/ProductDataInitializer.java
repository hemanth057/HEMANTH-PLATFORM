package in.stonedelivery.product;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductDataInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) {
        System.out.println(
            "Product initialization skipped. Fencing Stones will be managed by a separate module."
        );
    }
}