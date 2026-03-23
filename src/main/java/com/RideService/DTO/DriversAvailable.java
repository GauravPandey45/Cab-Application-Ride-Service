package com.RideService.DTO;

import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class DriversAvailable {
	
	private UUID driverId;
	private String driverName;
	private String phone;
	private String email;
	private List<Double> location;
	private String type;
	private String acType;
	private String brand;
	private String model;
	private String regNo;

}
