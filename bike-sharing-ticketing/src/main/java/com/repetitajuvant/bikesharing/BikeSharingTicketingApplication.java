package com.repetitajuvant.bikesharing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BikeSharingTicketingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BikeSharingTicketingApplication.class, args);
        System.out.println("\n==============================================");
        System.out.println("Bike Sharing Ticketing System - AVVIATO");
        System.out.println("==============================================");
        System.out.println("API disponibili su: http://localhost:8080/api");
        System.out.println("H2 Console: http://localhost:8080/h2-console");
        System.out.println("JDBC URL: jdbc:h2:mem:bikesharing");
        System.out.println("Username: sa");
        System.out.println("Password: (vuota)");
        System.out.println("==============================================\n");
    }
}
