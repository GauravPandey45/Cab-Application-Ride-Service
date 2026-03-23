package com.RideService.Entities;

import java.util.UUID;

import com.RideService.Enums.DriverStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;

@Data
@Entity
public class DriverDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID Id;
	
	@Column(nullable = false, unique = true)
	private UUID driverId;
	
	@Column(nullable = false)
	private String drivername;
	
	@Column(nullable = false)
	private String phone;
	
	@Column(nullable = false)
	private String email;
	
	@OneToOne(mappedBy = "driver", cascade = CascadeType.ALL)
	private CarDetails carDetails;
	
	@Column(nullable = false)
	private String address;
	
	@Column(nullable = false)
	private String role;
	
	@JsonIgnore
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private DriverStatus status;

}
