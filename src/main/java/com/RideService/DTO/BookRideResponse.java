package com.RideService.DTO;

import java.util.UUID;

import lombok.Data;

@Data
public class BookRideResponse {
	
	private UUID rideId;
	private String statusCode;
	private String status;
	private String message;
}
