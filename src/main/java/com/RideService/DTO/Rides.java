package com.RideService.DTO;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rides {
	
	private UUID driverId;
	private String driverName;
	private String type;
	private String acType;
	private String brand;
	private String model;
	private String regNo;
	private Double pickupDistance;
	private Double pickupDuration;
	private Double fare;

}
