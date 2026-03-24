package com.repetitajuvant.bikesharing.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bikes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bike {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String bikeCode;
    
    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station currentStation;
    
    @Column(nullable = false)
    private Boolean available = true;
    
    @Column(nullable = false)
    private Boolean inMaintenance = false;
    
    @Column
    private LocalDateTime lastMaintenanceDate;
    
    @Column
    private Integer totalRides = 0;
    
    @Column
    private Double totalKilometers = 0.0;
}
