 package com.RideService.Entities;

import java.util.UUID;

import com.RideService.Enums.RideStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "rides")
public class RidesDetails {
	
	@JsonIgnore
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID rideId;
	private UUID driverId;
	private String username;
	private String customerMail;
	private String customerPhone;
	private int otp;
	private String source;
	private String destination;
	private double fare;
	
	@Enumerated(EnumType.STRING)
	private RideStatus status;
}
