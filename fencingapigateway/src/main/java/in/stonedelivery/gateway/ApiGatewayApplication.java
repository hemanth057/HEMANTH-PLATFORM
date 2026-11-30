
package in.stonedelivery.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                ApiGatewayApplication.class,
                args
        );

        System.out.println("==================================");
        System.out.println(" HEMANTH API GATEWAY STARTED");
        System.out.println(" MARKETPLACE ROUTING READY");
        System.out.println(" BUS BOOKING ROUTING READY");
        System.out.println("==================================");
    }
}
