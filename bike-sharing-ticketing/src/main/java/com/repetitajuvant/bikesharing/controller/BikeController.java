package com.repetitajuvant.bikesharing.controller;

import com.repetitajuvant.bikesharing.model.Bike;
import com.repetitajuvant.bikesharing.service.BikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bikes")
@CrossOrigin(origins = "*")
public class BikeController {

    @Autowired
    private BikeService bikeService;

    @GetMapping
    public ResponseEntity<List<Bike>> getAllBikes() {
        return ResponseEntity.ok(bikeService.getAllBikes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bike> getBikeById(@PathVariable Long id) {
        return ResponseEntity.ok(bikeService.getBikeById(id));
    }

    @GetMapping("/code/{bikeCode}")
    public ResponseEntity<Bike> getBikeByCode(@PathVariable String bikeCode) {
        return ResponseEntity.ok(bikeService.getBikeByCode(bikeCode));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Bike>> getAvailableBikes() {
        return ResponseEntity.ok(bikeService.getAvailableBikes());
    }

    @GetMapping("/in-maintenance")
    public ResponseEntity<List<Bike>> getBikesInMaintenance() {
        return ResponseEntity.ok(bikeService.getBikesInMaintenance());
    }

    @PostMapping
    public ResponseEntity<Bike> createBike(@RequestBody Bike bike) {
        Bike createdBike = bikeService.createBike(bike);
        return new ResponseEntity<>(createdBike, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bike> updateBike(@PathVariable Long id, @RequestBody Bike bike) {
        return ResponseEntity.ok(bikeService.updateBike(id, bike));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBike(@PathVariable Long id) {
        bikeService.deleteBike(id);
        return ResponseEntity.noContent().build();
    }
}
