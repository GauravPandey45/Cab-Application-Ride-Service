package com.RideService.DTO;

import lombok.Data;

@Data
public class BookRideRequest {
	
	private String source;
	private String destination;
	private Rides ride;
}
