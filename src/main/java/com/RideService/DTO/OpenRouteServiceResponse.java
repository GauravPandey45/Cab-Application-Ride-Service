package com.RideService.DTO;

import lombok.Data;

@Data
public class OpenRouteServiceResponse {

	private Double distance;
	private Double duration;
	private String geometry;
	private Double fare;
}
