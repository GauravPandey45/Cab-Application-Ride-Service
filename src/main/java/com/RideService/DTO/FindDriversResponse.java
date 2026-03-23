package com.RideService.DTO;

import java.util.List;

import lombok.Data;

@Data
public class FindDriversResponse {
	
	private List<DriversAvailable> availableDrivers;

}
