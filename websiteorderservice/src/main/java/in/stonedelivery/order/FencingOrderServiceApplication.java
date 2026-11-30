
package in.stonedelivery.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class FencingOrderServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                FencingOrderServiceApplication.class,
                args
        );

        System.out.println(
                "========================================"
        );
        System.out.println(
                " HEMANTH ORDER SERVICE STARTED SUCCESSFULLY"
        );
        System.out.println(
                " BUS BOOKING MODULE READY"
        );
        System.out.println(
                "========================================"
        );
    }
}
