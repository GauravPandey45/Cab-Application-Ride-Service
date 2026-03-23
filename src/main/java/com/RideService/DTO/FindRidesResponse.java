package com.RideService.DTO;

import lombok.Data;

@Data
public class FindRidesResponse {
	
	private RidesData ridesData;
	private String statusCode;
	private String status;
	private String message;

}
