package com.RideService.Kafka.DTO;

import com.RideService.DTO.Rides;
import com.RideService.Enums.RideStatus;

import lombok.Data;

@Data
public class RideEventDTO {
	
	private String customerMail;
	private String customerPhone;
	private String source;
	private String destination;
	private Rides rides;
	private RideStatus event;

}
