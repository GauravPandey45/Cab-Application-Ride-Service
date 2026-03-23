package com.RideService.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.RideService.Entities.RidesDetails;
import com.RideService.Enums.RideStatus;

@Repository
public interface RidesRepository extends JpaRepository<RidesDetails, UUID> {
	
	RidesDetails findByUsername(String username);

//	@Query("Select r from Rides r where r.customerId= :customerId and r.status= :status")
//	Rides getBookedCustomer(@Param("customerId") int customerId, @Param("status") RideStatus status);
	
}
