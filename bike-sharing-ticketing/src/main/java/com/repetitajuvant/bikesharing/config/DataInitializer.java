package com.repetitajuvant.bikesharing.config;

import com.repetitajuvant.bikesharing.model.Bike;
import com.repetitajuvant.bikesharing.model.Station;
import com.repetitajuvant.bikesharing.model.Technician;
import com.repetitajuvant.bikesharing.repository.BikeRepository;
import com.repetitajuvant.bikesharing.repository.StationRepository;
import com.repetitajuvant.bikesharing.repository.TechnicianRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Inizializzazione dati di esempio...");

        // Crea 10 stazioni
        List<Station> stations = createStations();
        stationRepository.saveAll(stations);
        System.out.println("✓ Creato " + stations.size() + " stazioni");

        // Crea 5 tecnici
        List<Technician> technicians = createTechnicians();
        technicianRepository.saveAll(technicians);
        System.out.println("✓ Creato " + technicians.size() + " tecnici");

        // Crea 100 bici
        List<Bike> bikes = createBikes(stations);
        bikeRepository.saveAll(bikes);
        System.out.println("✓ Creato " + bikes.size() + " biciclette");

        System.out.println("Inizializzazione completata!\n");
    }

    private List<Station> createStations() {
        List<Station> stations = new ArrayList<>();
        
        String[] stationNames = {
            "Piazza Duomo", "Stazione Centrale", "Parco Sempione",
            "Navigli", "Porta Venezia", "Citylife", "Isola",
            "Brera", "Corso Buenos Aires", "Porta Romana"
        };
        
        String[] addresses = {
            "Piazza del Duomo, Milano",
            "Piazza Duca d'Aosta, Milano",
            "Viale Byron, Milano",
            "Alzaia Naviglio Grande, Milano",
            "Corso Buenos Aires 33, Milano",
            "Piazza Tre Torri, Milano",
            "Via Borsieri 4, Milano",
            "Via Brera 28, Milano",
            "Corso Buenos Aires 76, Milano",
            "Corso di Porta Romana 96, Milano"
        };

        for (int i = 0; i < stationNames.length; i++) {
            Station station = new Station();
            station.setName(stationNames[i]);
            station.setAddress(addresses[i]);
            station.setCapacity(15);
            station.setLatitude(45.464 + (i * 0.01));
            station.setLongitude(9.188 + (i * 0.01));
            station.setActive(true);
            stations.add(station);
        }
        
        return stations;
    }

    private List<Technician> createTechnicians() {
        List<Technician> technicians = new ArrayList<>();
        
        String[][] techData = {
            {"Mario", "Rossi", "TECH001", "mario.rossi@bikesharing.it", "+39 333 1234567"},
            {"Luigi", "Bianchi", "TECH002", "luigi.bianchi@bikesharing.it", "+39 333 2345678"},
            {"Giuseppe", "Verdi", "TECH003", "giuseppe.verdi@bikesharing.it", "+39 333 3456789"},
            {"Anna", "Ferrari", "TECH004", "anna.ferrari@bikesharing.it", "+39 333 4567890"},
            {"Maria", "Romano", "TECH005", "maria.romano@bikesharing.it", "+39 333 5678901"}
        };

        for (String[] data : techData) {
            Technician technician = new Technician();
            technician.setFirstName(data[0]);
            technician.setLastName(data[1]);
            technician.setEmployeeCode(data[2]);
            technician.setEmail(data[3]);
            technician.setPhoneNumber(data[4]);
            technician.setActive(true);
            technician.setMaxDailyInterventions(8);
            technicians.add(technician);
        }
        
        return technicians;
    }

    private List<Bike> createBikes(List<Station> stations) {
        List<Bike> bikes = new ArrayList<>();
        
        for (int i = 1; i <= 100; i++) {
            Bike bike = new Bike();
            bike.setBikeCode(String.format("BIKE%03d", i));
            
            // Distribuisci le bici tra le stazioni
            int stationIndex = (i - 1) % stations.size();
            bike.setCurrentStation(stations.get(stationIndex));
            
            bike.setAvailable(true);
            bike.setInMaintenance(false);
            bike.setTotalRides((int) (Math.random() * 500));
            bike.setTotalKilometers(Math.random() * 1000);
            
            // Alcune bici hanno già avuto manutenzione
            if (i % 10 == 0) {
                bike.setLastMaintenanceDate(LocalDateTime.now().minusDays((int) (Math.random() * 90)));
            }
            
            bikes.add(bike);
        }
        
        return bikes;
    }
}
