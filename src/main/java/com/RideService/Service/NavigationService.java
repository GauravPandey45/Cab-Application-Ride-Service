package com.RideService.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.RideService.DTO.OpenRouteServiceRequest;
import com.RideService.DTO.OpenRouteServiceResponse;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class NavigationService {

	@Value("${openroute.api.key}")
	private String API_KEY;

	@Value("${openroute.geocode.url}")
	private String GEOCODE_URL;

	@Value("${openroute.distance.url}")
	private String DISTANCE_URL;

	@Value("${openroute.distance.unit}")
	private Double DISTANCE_UNIT;

	@Value("${openroute.duration.unit}")
	private Double DURATION_UNIT;

	@Autowired
	private RestTemplate restTemplate = new RestTemplate();

	public List<Double> getCoordinates(String address) throws Exception {
		List<Double> routes = null;
		double longitude;
		double latitude;
		String url = GEOCODE_URL.replace("Api_Key", API_KEY).replace("Location", address);
		JsonNode response = restTemplate.getForObject(url, JsonNode.class);
		JsonNode features = response.path("features");
		if (!features.isArray() || features.size() == 0) {
			log.error("No coordinates found for address: " + address);
			throw new RuntimeException("No coordinates found for address: " + address);
		}
		JsonNode coordinates = features.path(0).path("geometry").path("coordinates");
		if (!coordinates.isArray() || coordinates.size() < 2) {
			log.error("Invalid coordinate structure returned by API.");
			throw new RuntimeException("Invalid coordinate structure returned by API");
		}
		longitude = coordinates.get(0).asDouble();
		latitude = coordinates.get(1).asDouble();
		routes = List.of(longitude, latitude);
		return routes;
	}

	public OpenRouteServiceResponse getDistanceAndDuration(OpenRouteServiceRequest openRouteServiceRequest)
			throws Exception {
		OpenRouteServiceResponse openRouteServiceResponse = null;
		Double distance, duration;
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", API_KEY);
		headers.setContentType(MediaType.APPLICATION_JSON);
		Map<String, List<List<Double>>> requestBody = new HashMap<>();
		List<List<Double>> coordinates = openRouteServiceRequest.getCoordinates();
		requestBody.put("coordinates", coordinates);
		log.info("Request Sent:{}", requestBody);
		HttpEntity<Map<String, List<List<Double>>>> entity = new HttpEntity<>(requestBody, headers);
		ResponseEntity<JsonNode> response = restTemplate.postForEntity(DISTANCE_URL, entity, JsonNode.class);
		log.info("Response Status:{}", response.getStatusCode());
		JsonNode body = response.getBody();
		log.info("Response Received:{}", body);
		if (body == null || !body.has("routes") || body.get("routes").size() == 0) {
			log.error("No routes found in response");
			throw new RuntimeException("No routes found in response");
		}
		JsonNode routes = body.path("routes");
		log.info("routes:{}", routes);
		JsonNode firstRoute = routes.get(0);
		log.info("firstRoute:{}", firstRoute);
		JsonNode segments = firstRoute.path("segments");
		log.info("segments:{}", segments);
		String geometry = firstRoute.path("geometry").asText();
		if (segments != null && segments.size() > 0) {
			distance = segments.get(0).get("distance").asDouble();
			log.info("Distance: ", distance);
			duration = segments.get(0).get("duration").asDouble();
			log.info("Duration: ", duration);
			if (distance != null && duration != null) {
				distance = BigDecimal.valueOf(distance/DISTANCE_UNIT)
						.setScale(2, RoundingMode.HALF_UP).doubleValue();;
				duration = Math.ceil(duration/DURATION_UNIT);
				openRouteServiceResponse = new OpenRouteServiceResponse();
				openRouteServiceResponse.setDistance(distance);
				openRouteServiceResponse.setDuration(duration);
				openRouteServiceResponse.setGeometry(geometry);
				
			} else {
				log.error("distance and duration are null or empty");
				throw new RuntimeException("distance and duration are null or empty");
			}
		} else {
			log.error("No segments found in routes");
			throw new RuntimeException("No segments found in routes");
		}
		return openRouteServiceResponse;
	}
}
