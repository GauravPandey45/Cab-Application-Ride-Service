package com.RideService.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.RideService.Entities.CarDetails;

@Repository
public interface CarDetailsRepository extends JpaRepository<CarDetails, UUID>{

}
