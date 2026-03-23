package com.RideService.Entities;


import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;

@Data
@Entity
public class CarDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID cardId;
	
	@OneToOne
	@JoinColumn(name = "driverId", referencedColumnName = "driverId")
	private DriverDetails driver;
	
	@Column(nullable = false)
	private String brand;
	
	@Column(nullable = false)
	private String model;
	
	@Column(nullable = false)
	private String type;
	
	@Column(nullable = false)
	private String acType;
	
	@Column(nullable = false)
	private String regNo;

}
