package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("entreprise-service", r -> r.path("/entreprise/**", "/equipe/**")
                        .uri("lb://ENTREPRISE-SERVICE"))
                .route("projet-service", r -> r.path("/projet/**")
                        .uri("lb://PROJET-SERVICE"))
                .build();
    }
}