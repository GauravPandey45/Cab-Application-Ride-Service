package com.RideService.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.RideService.Entities.DriverDetails;
import com.RideService.Enums.DriverStatus;

@Repository
public interface DriverRepository extends JpaRepository<DriverDetails, UUID> {

	@Query("Select d from DriverDetails d where d.status= :status")
	List<DriverDetails> findByDriverStatus(@Param("status") DriverStatus status);

}
