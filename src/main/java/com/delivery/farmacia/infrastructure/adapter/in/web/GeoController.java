package com.delivery.farmacia.infrastructure.adapter.in.web;

import com.delivery.farmacia.infrastructure.geo.GoogleGeocodingService;
import com.delivery.farmacia.infrastructure.geo.ReverseGeocodeResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/geo")
public class GeoController {

    private final GoogleGeocodingService googleGeocodingService;

    public GeoController(GoogleGeocodingService googleGeocodingService) {
        this.googleGeocodingService = googleGeocodingService;
    }

    @GetMapping("/reverse")
    public ResponseEntity<?> reverse(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "lang", required = false) String lang
    ) {
        if (!googleGeocodingService.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ErrorBody("GOOGLE_MAPS_NOT_CONFIGURED", "Google Maps API Key no configurada"));
        }
        try {
            ReverseGeocodeResult r = googleGeocodingService.reverse(lat, lon, lang);
            return ResponseEntity.ok(r);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(new ErrorBody("GOOGLE_GEOCODING_ERROR", e.getMessage() == null ? "Error" : e.getMessage()));
        }
    }

    public record ErrorBody(String code, String message) {}
}

