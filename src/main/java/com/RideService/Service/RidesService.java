package com.RideService.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.RideService.Constants.AppConstants;
import com.RideService.DTO.ApiResponse;
import com.RideService.DTO.BookRideRequest;
import com.RideService.DTO.BookRideResponse;
import com.RideService.DTO.DriversAvailable;
import com.RideService.DTO.FindDriversResponse;
import com.RideService.DTO.FindRidesRequest;
import com.RideService.DTO.FindRidesResponse;
import com.RideService.DTO.OpenRouteServiceRequest;
import com.RideService.DTO.OpenRouteServiceResponse;
import com.RideService.DTO.Rides;
import com.RideService.DTO.RidesData;
import com.RideService.Entities.RidesDetails;
import com.RideService.Enums.RideStatus;
import com.RideService.Repository.CustomerRepository;
import com.RideService.Repository.DriverRepository;
import com.RideService.Repository.RidesRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RidesService {

	@Value("${openroute.Base.fare}")
	private double BASE_FARE;

	@Value("${openroute.rate.per.km}")
	private double RATE_PER_KM;

	@Value("${openroute.rate.per.min}")
	private double RATE_PER_MIN;

	@Value("${AuthService.driver.url}")
	private String driverUrl;

	@Autowired
	RidesRepository ridesRepository;

	@Autowired
	CustomerRepository customerRepository;

	@Autowired
	DriverRepository driverRepository;

	@Autowired
	NavigationService navigationService;

	@Autowired
	KafkaEventProducer kafkaEventProducer;

	@Autowired
	RestTemplate restTemplate;

	public FindRidesResponse findRides(FindRidesRequest findRidesRequest, Map<String, String> headers)
			throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		ApiResponse apiResponse = null;
		FindRidesResponse findRidesResponse = new FindRidesResponse();
		List<DriversAvailable> driversAvailable = null;
		FindDriversResponse findDriversResponse = null;
		OpenRouteServiceRequest openRouteServiceRequest = null;
		OpenRouteServiceResponse openRouteServiceResponse = null;
		RidesData ridesData = null;
		String source, destination, username;
		RidesDetails ridesDetails = new RidesDetails();
		if (Objects.nonNull(findRidesRequest.getUsername()) && !findRidesRequest.getUsername().isEmpty()) {
			log.info("Fetching Username from findRidesRequest");
			username = findRidesRequest.getUsername();
			RidesDetails customer = ridesRepository.findByUsername(username);
			if (Objects.nonNull(customer) && Objects.nonNull(customer.getUsername())
					&& !customer.getUsername().isEmpty()) {
				if (customer.getStatus().equals(RideStatus.ONGOING)) {
					log.info("Customer is already in a Ride");
					findRidesResponse.setStatus(AppConstants.FIND_RIDES_SUCCESS);
					findRidesResponse.setStatusCode(AppConstants.IN_RIDE_STATUSCODE);
					findRidesResponse.setMessage(AppConstants.IN_RIDE_MESSAGE);
					return findRidesResponse;
				}
			} else if ((Objects.nonNull(customer) && Objects.nonNull(customer.getUsername())
					&& !customer.getUsername().isEmpty()
					&& (customer.getStatus().equals(RideStatus.COMPLETED)
							|| customer.getStatus().equals(RideStatus.CANCELLED)))
					|| (Objects.isNull(customer) || customer.getUsername().isEmpty())) {
				log.info("Customer is available, calling Authservice to find available drivers");
				ResponseEntity<ApiResponse> response = restTemplate.getForEntity(driverUrl, ApiResponse.class);
				log.info("Response received from Authservice:{}", response);
				apiResponse = response.getBody();
				log.info("apiResponse:{}", apiResponse);
				if (apiResponse != null && apiResponse.getResponse() != null) {
					findDriversResponse = mapper.convertValue(apiResponse.getResponse(), FindDriversResponse.class);
					log.info("findDriversResponse:{}", findDriversResponse);
				}
				if (Objects.isNull(findDriversResponse)
						|| (Objects.nonNull(findDriversResponse) && findDriversResponse.getAvailableDrivers() == null
								|| findDriversResponse.getAvailableDrivers().isEmpty())) {
					log.error("Drivers Not Available at the moment");
					findRidesResponse.setStatus(AppConstants.FIND_RIDES_FAILED);
					findRidesResponse.setStatusCode(AppConstants.DRIVERS_NOT_AVAILABLE_STATUSCODE);
					findRidesResponse.setMessage(AppConstants.DRIVERS_NOT_AVAILABLE_MESSAGE);
					return findRidesResponse;
				} else {
					log.info("Drivers are available");
					driversAvailable = findDriversResponse.getAvailableDrivers();
					source = findRidesRequest.getSource();
					destination = findRidesRequest.getDestination();
					if (Objects.nonNull(source) && !source.isEmpty() && Objects.nonNull(destination)
							&& !destination.isEmpty()) {
						log.info("Calling navigationService to fetch source and destination coordinates");
						final List<Double> srcCoordinates = navigationService.getCoordinates(source);
						log.info("Source geocode API response:{}", srcCoordinates);
						final List<Double> desCoordinates = navigationService.getCoordinates(destination);
						log.info("Destination geocode API response:{}", desCoordinates);
						if (srcCoordinates != null && !srcCoordinates.isEmpty() && desCoordinates != null
								&& !desCoordinates.isEmpty()) {
							openRouteServiceRequest = new OpenRouteServiceRequest();
							openRouteServiceRequest.setCoordinates(List.of(srcCoordinates, desCoordinates));
							log.info(
									"Calling navigationService to fetch distance and duration for source and destination");
							openRouteServiceResponse = navigationService
									.getDistanceAndDuration(openRouteServiceRequest);
							log.info("setting rides details for each available driver");
							List<Rides> availableRides = driversAvailable.stream().filter(Objects::nonNull)
									.map((driver) -> {
										Rides rides = new Rides();
										rides.setDriverId(driver.getDriverId());
										rides.setDriverName(driver.getDriverName());
										rides.setBrand(driver.getBrand());
										rides.setModel(driver.getModel());
										rides.setType(driver.getType());
										rides.setAcType(driver.getAcType());
										rides.setRegNo(driver.getRegNo());
										try {
											OpenRouteServiceRequest request = new OpenRouteServiceRequest();
											log.info("Location:{}", driver.getLocation());
											log.info("srcCoordinates:{}", srcCoordinates);
											request.setCoordinates(List.of(driver.getLocation(), srcCoordinates));
											log.info("OpenRouteServiceRequest:{}", request);
											OpenRouteServiceResponse navresponse = new OpenRouteServiceResponse();
											log.info(
													"Calling navigationService to fetch distance and duration for driver location and source");
											navresponse = navigationService.getDistanceAndDuration(request);
											log.info("OpenRouteServiceResponse:{}", navresponse);
											if (navresponse != null && navresponse.getDistance() != null
													&& navresponse.getDuration() != null) {
												rides.setPickupDistance(navresponse.getDistance());
												rides.setPickupDuration(navresponse.getDuration());
												rides.setFare(calculateFare(navresponse, driver));
												log.info("rides:{}", rides);
											}
										} catch (Exception e) {
											log.error("Error for driver: {}", driver.getDriverId(), e);
										}
										return rides;
									}).toList();
							log.info("availableRides:{}", availableRides);
							log.info("Setting RidesData");
							ridesData = new RidesData();
							ridesData.setRides(availableRides);
							ridesData.setTripDistance(openRouteServiceResponse.getDistance());
							ridesData.setTripDuration(openRouteServiceResponse.getDuration());
							ridesData.setGeometry(openRouteServiceResponse.getGeometry());
							log.info("RideData:{}", ridesData);
							findRidesResponse.setRidesData(ridesData);
							findRidesResponse.setStatus(AppConstants.SUCCESS);
							findRidesResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
							findRidesResponse.setMessage(AppConstants.FIND_RIDES_SUCCESS);
							return findRidesResponse;
						}
					}
				}
			}
		}
		return findRidesResponse;
	}

	@Transactional
	public BookRideResponse bookRide(BookRideRequest bookRideRequest, Map<String, String> headers) throws Exception {
		BookRideResponse bookRideResponse = new BookRideResponse();
		RidesDetails ridesDetails = null;
		if (Objects.nonNull(bookRideRequest) && bookRideRequest.getRide().getDriverId() != null) {
			ridesDetails = new RidesDetails();
			log.info("Saving Ride details in Rides DB");
			ridesDetails.setDriverId(bookRideRequest.getRide().getDriverId());
			ridesDetails.setFare(bookRideRequest.getRide().getFare());
			ridesDetails.setOtp(generateOTP());
			ridesDetails.setUsername(headers.get("username"));
			ridesDetails.setSource(bookRideRequest.getSource());
			ridesDetails.setDestination(bookRideRequest.getDestination());
			ridesDetails.setStatus(RideStatus.BOOKED);
			ridesDetails = ridesRepository.save(ridesDetails);
			if (Objects.nonNull(ridesDetails) && ridesDetails.getRideId() != null) {
				bookRideResponse.setRideId(ridesDetails.getRideId());
				bookRideResponse.setStatus(AppConstants.SUCCESS);
				bookRideResponse.setStatusCode(AppConstants.SUCCESS_STATUSCODE);
				bookRideResponse.setMessage(AppConstants.BOOK_RIDES_SUCCESS);
			} else {
				bookRideResponse.setStatus(AppConstants.FAILED);
				bookRideResponse.setStatusCode(AppConstants.FAILED_STATUSCODE);
				bookRideResponse.setMessage(AppConstants.BOOK_RIDES_FAILED);
				return bookRideResponse;
			}
		} else {
			log.info("bookRideRequest is null or empty");
			bookRideResponse.setStatus(AppConstants.FAILED);
			bookRideResponse.setStatusCode(AppConstants.FAILED_STATUSCODE);
			bookRideResponse.setMessage(AppConstants.BOOK_RIDES_FAILED);
			return bookRideResponse;
		}
//		log.info("Ride details saved, Entering kafka ride booking event...");
//		RideEventDTO rideEventDTO = new RideEventDTO();
//		try {
//			log.info("Setting kafka ride booking event...");
//			rideEventDTO.setCustomerMail(headers.get("mail"));
//			rideEventDTO.setCustomerPhone(headers.get("phone"));
//			rideEventDTO.setDestination(ridesDetails.getDestination());
//			rideEventDTO.setSource(ridesDetails.getSource());
//			rideEventDTO.setRides(bookRideRequest.getRide());
//			rideEventDTO.setEvent(ridesDetails.getStatus());
//			log.debug("Ride booking DTO populated: {}", rideEventDTO);
//		} catch (Exception e) {
//			log.error("Exception occured during setting kafka ride booking event", e);
//		}
//		try {
//			log.info("Sending kafka ride booking event...");
//			kafkaEventProducer.sendRideEvent(rideEventDTO);
//			log.info("kafka ride booking event sent successfully");
//		} catch (Exception e) {
//			log.error("Exception occured while sending ride booking kafka event", e);
//		}
		return bookRideResponse;

	}
//	
//	@Transactional
//	public String completeRide(Map<String, String> headers) {
//		Customers customer =  customerRepository.findByUsername(headers.get("username"));
//		if(customer == null) {
//			log.error("Customer Not Found for username {}", headers.get("username"));
//			return "Customer Not Found";
//		}
//		
//		Rides rideDetails =  ridesRepository.getBookedCustomer(customer.getCustomerId(), RideStatus.BOOKED);
//		if(rideDetails == null) {
//			log.error("Ride details Not Found for customerId {}", customer.getCustomerId());
//			return "Ride Details Not Found";
//		}
//		
//		Optional<Rides> ride = ridesRepository.findById(rideDetails.getRideId());
//		if(ride.isEmpty()) {
//			log.error("Ride Not Found For rideId: {}", rideDetails.getRideId());
//			return "Ride Not Found For rideId: " + rideDetails.getRideId();
//		}
//		
//		Optional<Drivers> driver = driversRepository.findById(rideDetails.getDriverId());
//		if(driver.isEmpty()) {
//		log.error("Driver Not Found For DriverId: {}", rideDetails.getDriverId());
//		return "Driver Not Found for DriverId: " + rideDetails.getDriverId();
//		}
//		Rides rides = ride.get();
//		rides.setStatus(RideStatus.COMPLETED);
//		ridesRepository.save(rides);
//		customer.setCustomerStatus(CustomerStatus.FREE);
//		customerRepository.save(customer);
//		Drivers driverdetail = driver.get();
//		driverdetail.setDriverStatus(DriverStatus.AVAILABLE);
//		driversRepository.save(driverdetail);
//		
//		log.info("Entering kafka ride complete event...");
//		RideEventDTO rideEventDTO = new RideEventDTO();
//		try {
//		log.info("Setting kafka ride complete event...");
//		rideEventDTO.setCustomerMail(rides.getCustomerMail());
//		rideEventDTO.setCustomerPhone(rides.getCustomerPhone());
//		rideEventDTO.setDestination(rides.getDestination());
//		rideEventDTO.setSource(rides.getSource());
//		rideEventDTO.setEvent(rides.getStatus());
//		log.debug("Ride complete DTO populated: {}", rideEventDTO);
//		}catch (Exception e) {
//			log.error("Exception occured during setting kafka ride complete event", e);
//		}
//		try{
//			log.info("Sending kafka ride complete event...");
//			kafkaEventProducer.sendRideEvent(rideEventDTO);
//			log.info("kafka ride complete event sent successfully");
//		}catch (Exception e) {
//			log.error("Exception occured while sending ride complete kafka event", e);
//		}
//		log.info("Ride {} completed successfully for customer {} and driver {}", rides.getRideId(), rides.getCustomerId(), rides.getDriverId() );
//		return "Ride Completed Successfully for rideId: "+rides.getRideId();
//	}
//	
//	@Transactional
//	public String cancelRide(Map<String, String> headers) {
//		Customers customer =  customerRepository.findByUsername(headers.get("username"));
//		if(customer == null) {
//			log.error("Customer Not Found for username {}", headers.get("username"));
//			return "Customer Not Found";
//		}
//		
//		Rides rideDetails =  ridesRepository.getBookedCustomer(customer.getCustomerId(), RideStatus.BOOKED);
//		if(rideDetails == null) {
//			log.error("Ride details Not Found for customerId {}", customer.getCustomerId());
//			return "Ride Details Not Found";
//		}
//		
//		Optional<Rides> ride = ridesRepository.findById(rideDetails.getRideId());
//		if(ride.isEmpty()) {
//			log.error("Ride Not Found For rideId: {}", rideDetails.getRideId());
//			return "Ride Not Found For rideId: " + rideDetails.getRideId();
//		}
//		
//		Optional<Drivers> driver = driversRepository.findById(rideDetails.getDriverId());
//		if(driver.isEmpty()) {
//		log.error("Driver Not Found For DriverId: {}", rideDetails.getDriverId());
//		return "Driver Not Found for DriverId: " + rideDetails.getDriverId();
//		}
//		Rides rides = ride.get();
//		rides.setStatus(RideStatus.CANCELLED);
//		ridesRepository.save(rides);
//		customer.setCustomerStatus(CustomerStatus.FREE);
//		customerRepository.save(customer);
//		Drivers driverdetail = driver.get();
//		driverdetail.setDriverStatus(DriverStatus.AVAILABLE);
//		driversRepository.save(driverdetail);
//		
//		log.info("Entering kafka ride cancel event...");
//		RideEventDTO rideEventDTO = new RideEventDTO();
//		try {
//		log.info("Setting kafka ride cancel event...");
//		rideEventDTO.setCustomerMail(rides.getCustomerMail());
//		rideEventDTO.setCustomerPhone(rides.getCustomerPhone());
//		rideEventDTO.setDestination(rides.getDestination());
//		rideEventDTO.setSource(rides.getSource());
//		rideEventDTO.setEvent(rides.getStatus());
//		log.debug("Ride cancel DTO populated: {}", rideEventDTO);
//		}catch (Exception e) {
//			log.error("Exception occured during setting kafka ride cancel event", e);
//		}
//		try{
//			log.info("Sending kafka ride cancel event...");
//			kafkaEventProducer.sendRideEvent(rideEventDTO);
//			log.info("kafka ride cancel event sent successfully");
//		}catch (Exception e) {
//			log.error("Exception occured while sending ride cancel kafka event", e);
//		}
//		log.info("Ride {} cancelled for customer {} and driver {}", rides.getRideId(), rides.getCustomerId(), rides.getDriverId() );
//		return "Ride Cancelled Sucessfully for rideId: "+rides.getRideId();
//		
//	}
//	

	private Double calculateFare(OpenRouteServiceResponse openRouteServiceResponse, DriversAvailable drivers) {
		Double distance, duration, totalFare;
		distance = openRouteServiceResponse.getDistance();
		duration = openRouteServiceResponse.getDuration();
		totalFare = Math.ceil(BASE_FARE + (distance * RATE_PER_KM) + (duration * RATE_PER_MIN));
		if (drivers.getType() == "SUV" && drivers.getAcType() == "AC") {
			totalFare = totalFare + 60.0;
		} else if (drivers.getType() == "SUV" && drivers.getAcType() == "Non-AC") {
			totalFare = totalFare + 40.0;
		} else if (drivers.getType() == "Sedan" && drivers.getAcType() == "AC") {
			totalFare = totalFare + 20.0;
		}
		return totalFare;
	}

	private int generateOTP() {
		Random random = new Random();
		int otp = random.nextInt(1000, 9000);
		return otp;
	}

}
