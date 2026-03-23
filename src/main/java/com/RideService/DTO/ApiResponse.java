package com.RideService.DTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class ApiResponse {
	
	private Object response;
	private String statusCode;
	private String status;
	private String message;
	
}
