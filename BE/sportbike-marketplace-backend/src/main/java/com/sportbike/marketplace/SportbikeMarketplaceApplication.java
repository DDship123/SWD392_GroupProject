package com.sportbike.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SportbikeMarketplaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SportbikeMarketplaceApplication.class, args);
    }
}
