package org.example.rideshare.controller;

import jakarta.validation.Valid;
import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.model.Ride;
import org.example.rideshare.service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    @Autowired
    private RideService rideService;

    // Create ride (passenger)
    @PostMapping("/rides")
    public ResponseEntity<Ride> createRide(@Valid @RequestBody CreateRideRequest req,
                                           Authentication authentication) {
        String username = authentication.getName();
        Ride ride = rideService.createRide(username, req);
        return ResponseEntity.ok(ride);
    }

    // Complete ride (driver or user)
    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable String rideId,
                                             Authentication authentication) {
        String username = authentication.getName();
        Ride ride = rideService.completeRide(username, rideId);
        return ResponseEntity.ok(ride);
    }

    // Get rides for logged-in user
    @GetMapping("/user/rides")
    public ResponseEntity<List<Ride>> getUserRides(Authentication authentication) {
        String username = authentication.getName();
        List<Ride> rides = rideService.getRidesForUser(username);
        return ResponseEntity.ok(rides);
    }
}
