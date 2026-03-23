package com.RideService.DTO;

import java.util.List;

import lombok.Data;

@Data
public class OpenRouteServiceRequest {
	
	private List<List<Double>> coordinates;
	

}
