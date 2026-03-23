package com.RideService.Controllers;

import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.RideService.Constants.AppConstants;
import com.RideService.DTO.ApiResponse;
import com.RideService.DTO.BookRideRequest;
import com.RideService.DTO.BookRideResponse;
import com.RideService.DTO.FindRidesRequest;
import com.RideService.DTO.FindRidesResponse;
import com.RideService.DTO.RidesData;
import com.RideService.Entities.RidesDetails;
import com.RideService.Service.RidesService;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/rides")
@Tag(name = "Rides APIs")
public class RidesController {

	@Autowired
	RidesService ridesService;

	@PostMapping("/findRides")
	public ApiResponse findrides(@RequestBody String request, @RequestHeader Map<String, String> headers)
			throws Exception {
		log.info("Received find Rides request: {}", request);
		ObjectMapper mapper = new ObjectMapper();
		FindRidesRequest findRidesRequest = null;
		FindRidesResponse findRidesResponse = null;
		RidesData ridesData = null;
		ApiResponse apiResponse = ApiResponse.builder().statusCode(AppConstants.FAILED_STATUSCODE)
				.status(AppConstants.FAILED).message(AppConstants.FIND_RIDES_FAILED).build();
		try {
			findRidesRequest = mapper.readValue(request, FindRidesRequest.class);
			findRidesResponse = ridesService.findRides(findRidesRequest, headers);
			if (findRidesResponse.getStatus().equalsIgnoreCase(AppConstants.SUCCESS)) {
				ridesData = findRidesResponse.getRidesData();
				if (ridesData.getRides() != null) {
					log.info("Rides found successfully: {}", ridesData);
					apiResponse = ApiResponse.builder().response(ridesData)
							.statusCode(findRidesResponse.getStatusCode()).status(findRidesResponse.getStatus())
							.message(findRidesResponse.getMessage()).build();
				} else {
					log.error("Rides not found: ridesData is null or empty");
					apiResponse = ApiResponse.builder().response(ridesData)
							.statusCode(findRidesResponse.getStatusCode()).status(findRidesResponse.getStatus())
							.message(findRidesResponse.getMessage()).build();
				}
			} else {
				log.info("Find Rides Failed");
				apiResponse = ApiResponse.builder().response(ridesData).statusCode(findRidesResponse.getStatusCode())
						.status(findRidesResponse.getStatus()).message(findRidesResponse.getMessage()).build();
			}
			return apiResponse;
		} catch (Exception e) {
			log.error("Exception occured while finding ride", e);
		}
		return apiResponse;
	}

	@PostMapping("/bookRide")
	public ApiResponse rideBooked(@RequestBody String request, @RequestHeader Map<String, String> headers) throws Exception {
		log.info("Received Ride booking request: {}",request);
		ObjectMapper mapper = new ObjectMapper();
		BookRideRequest bookRideRequest = null;
		BookRideResponse bookRideResponse = null;
		ApiResponse apiResponse = ApiResponse.builder().statusCode(AppConstants.FAILED_STATUSCODE)
				.status(AppConstants.FAILED).message(AppConstants.BOOK_RIDES_FAILED).build();
		try {
			bookRideRequest = mapper.readValue(request, BookRideRequest.class);
			bookRideResponse = ridesService.bookRide(bookRideRequest, headers);
			if (bookRideResponse.getStatus().equalsIgnoreCase(AppConstants.SUCCESS)) {
				if (bookRideResponse.getRideId() != null) {
					log.info("Ride Booked successfully: {}", bookRideResponse.getRideId());
					apiResponse = ApiResponse.builder().response(bookRideResponse.getRideId())
							.statusCode(bookRideResponse.getStatusCode()).status(bookRideResponse.getStatus())
							.message(bookRideResponse.getMessage()).build();
				} else {
					log.error("Rides Not Booked: ridesId is null or empty");
					apiResponse = ApiResponse.builder()
							.statusCode(bookRideResponse.getStatusCode()).status(bookRideResponse.getStatus())
							.message(bookRideResponse.getMessage()).build();
				}
			} else {
				log.info("Ride Booking Failed");
				apiResponse = ApiResponse.builder().statusCode(bookRideResponse.getStatusCode())
						.status(bookRideResponse.getStatus()).message(bookRideResponse.getMessage()).build();
			}
			return apiResponse;
		} catch (Exception e) {
			log.error("Exception occured while booking ride", e);
		}
		return apiResponse;
	}
//	
//	
//	@PutMapping("/completeRide")
//	public ResponseEntity<String> rideCompleted(@RequestHeader Map<String, String> headers) throws Exception {
//		try {
//			log.info("Received Ride completion request");
//			String completeRide = ridesService.completeRide(headers);
//			if(completeRide == null || completeRide.isEmpty()) {
//				log.warn("Ride completion failed: service returned null or empty");
//				return new ResponseEntity<>("Ride could not be completed. please try again.",HttpStatus.BAD_REQUEST);
//			}
//			log.info("Ride completed successfully");
//		return new ResponseEntity<>(completeRide,HttpStatus.OK);
//		} catch(Exception e) {
//			log.error("Exception occured while completing ride",e);
//			return new ResponseEntity<>("An error occured while completing the ride.",HttpStatus.INTERNAL_SERVER_ERROR);
//		}
//	}
//	
//	@PutMapping("/cancelRide")
//	public ResponseEntity<String> rideCancelled(@RequestHeader Map<String, String> headers) throws Exception {
//		try {
//			log.info("Received Ride cancellation request");
//			String cancelRide = ridesService.cancelRide(headers);
//			if(cancelRide == null || cancelRide.isEmpty()) {
//				log.warn("Ride cancellation failed: service returned null or empty");
//				return new ResponseEntity<>("Ride could not be cancelled. Please try again.",HttpStatus.BAD_REQUEST);
//			}
//			log.info("Ride cancelled successfully");
//		return new ResponseEntity<>(cancelRide,HttpStatus.OK);
//		} catch(Exception e) {
//			log.error("Exception occured while cancelling ride",e);
//			return new ResponseEntity<>("An error occured while cancelling the ride.",HttpStatus.INTERNAL_SERVER_ERROR);
//		}
//	}
}
