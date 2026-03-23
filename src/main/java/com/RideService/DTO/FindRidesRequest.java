package com.RideService.DTO;

import lombok.Data;

@Data
public class FindRidesRequest {
	
	private String username;
	private String source;
	private String destination;
}
