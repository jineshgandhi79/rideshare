package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.example.rideshare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    public Ride createRide(String username, CreateRideRequest req) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("user not found"));
        if (!"ROLE_USER".equals(user.getRole())) {
            throw new BadRequestException("only ROLE_USER can request rides");
        }
        Ride ride = new Ride(user.getId(), req.getPickupLocation(), req.getDropLocation());
        return rideRepository.save(ride);
    }

    public List<Ride> getPendingRidesForDriver() {
        return rideRepository.findByStatus("REQUESTED");
    }

    public Ride acceptRide(String driverUsername, String rideId) {
        User driver = userRepository.findByUsername(driverUsername)
                .orElseThrow(() -> new BadRequestException("driver not found"));

        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("only ROLE_DRIVER can accept rides");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("ride must be REQUESTED to accept");
        }

        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String username, String rideId) {
        // either driver or user can complete, but status must be ACCEPTED
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("ride not found"));

        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("ride must be ACCEPTED to complete");
        }

        // confirm that caller is either the ride owner or assigned driver
        User caller = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("user not found"));

        boolean isUser = caller.getId().equals(ride.getUserId());
        boolean isDriver = caller.getId().equals(ride.getDriverId());

        if (!isUser && !isDriver) {
            throw new BadRequestException("only assigned driver or owner can complete ride");
        }

        ride.setStatus("COMPLETED");
        return rideRepository.save(ride);
    }

    public List<Ride> getRidesForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("user not found"));
        return rideRepository.findByUserId(user.getId());
    }
}
