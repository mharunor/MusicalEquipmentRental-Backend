package com.musical.equipment.rental.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Duration;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/location")
public class LocationController {
	private final RestTemplate client;
	private final String zipCodeUrl;

	public LocationController(RestTemplateBuilder builder, @Value("${location.zip-code-url}") String zipCodeUrl) {
		this.client = builder.connectTimeout(Duration.ofSeconds(3)).readTimeout(Duration.ofSeconds(3)).build();
		this.zipCodeUrl = zipCodeUrl;
	}

	@GetMapping("/{zip}")
	public JsonNode lookup(@PathVariable String zip) {

		if (!zip.matches("[0-9]{5}"))
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a five-digit US ZIP code");

		try {
			return client.getForObject(zipCodeUrl, JsonNode.class, zip);
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ZIP code not found");

		} catch (RestClientException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Location service unavailable; try again later");

		}
	}
}