package com.delivery.farmacia.infrastructure.geo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class GoogleGeocodingService {

    private final RestTemplate restTemplate;
    private final String apiKey;

    public GoogleGeocodingService(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${farmacia.delivery.geo.google.api-key:}") String apiKey
    ) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(10))
                .build();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    public ReverseGeocodeResult reverse(double lat, double lon, String language) {
        if (!isConfigured()) {
            throw new IllegalStateException("GOOGLE_MAPS_API_KEY no configurada");
        }

        String url = UriComponentsBuilder
                .fromHttpUrl("https://maps.googleapis.com/maps/api/geocode/json")
                .queryParam("latlng", lat + "," + lon)
                .queryParam("language", (language == null || language.isBlank()) ? "es" : language)
                .queryParam("key", apiKey)
                .toUriString();

        ResponseEntity<Map> res = restTemplate.getForEntity(url, Map.class);
        Map body = res.getBody();
        if (body == null) {
            throw new IllegalStateException("Respuesta vacía de Google Geocoding");
        }

        String status = String.valueOf(body.getOrDefault("status", ""));
        if (!"OK".equalsIgnoreCase(status)) {
            String errorMessage = String.valueOf(body.getOrDefault("error_message", status));
            throw new IllegalStateException(errorMessage);
        }

        Object resultsObj = body.get("results");
        if (!(resultsObj instanceof List<?> results) || results.isEmpty()) {
            throw new IllegalStateException("Sin resultados");
        }

        Map best = null;
        for (Object it : results) {
            if (!(it instanceof Map<?, ?> m)) continue;
            Object typesObj = m.get("types");
            if (typesObj instanceof List<?> types) {
                if (types.contains("street_address") || types.contains("premise") || types.contains("route")) {
                    best = (Map) m;
                    break;
                }
            }
        }
        if (best == null) best = (Map) results.get(0);

        String formatted = best.get("formatted_address") != null ? String.valueOf(best.get("formatted_address")) : null;

        String streetNumber = null;
        String route = null;
        String localidad = null;
        String distrito = null;

        Object componentsObj = best.get("address_components");
        if (componentsObj instanceof List<?> components) {
            for (Object c : components) {
                if (!(c instanceof Map<?, ?> cm)) continue;
                String longName = cm.get("long_name") != null ? String.valueOf(cm.get("long_name")) : null;
                Object tObj = cm.get("types");
                if (!(tObj instanceof List<?> tList)) continue;

                if (tList.contains("street_number")) streetNumber = longName;
                if (tList.contains("route")) route = longName;

                if (localidad == null && (tList.contains("locality") || tList.contains("postal_town"))) {
                    localidad = longName;
                }

                if (distrito == null && (tList.contains("sublocality_level_1") || tList.contains("sublocality") || tList.contains("neighborhood"))) {
                    distrito = longName;
                }

                if (distrito == null && tList.contains("administrative_area_level_3")) distrito = longName;
                if (localidad == null && tList.contains("administrative_area_level_2")) localidad = longName;
            }
        }

        return new ReverseGeocodeResult(
                route,
                streetNumber,
                distrito,
                localidad,
                formatted,
                formatted
        );
    }
}

