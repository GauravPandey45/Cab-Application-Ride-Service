package com.RideService.DTO;


import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class RidesData {
	
	private UUID rideId;
	private Double tripDistance;
	private Double tripDuration;
	private String geometry;
	private List<Rides> rides;
	

}
