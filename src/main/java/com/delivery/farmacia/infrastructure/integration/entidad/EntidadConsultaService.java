package com.delivery.farmacia.infrastructure.integration.entidad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;

@Service
public class EntidadConsultaService {

    private final RestTemplate restTemplate;
    private final String url;
    private final String authorizationHeaderValue;

    public EntidadConsultaService(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${farmacia.delivery.external.entidad.url:https://dominio.s2o.pe/luxor-rappi/apirest/mantenimiento/consultarDataEntidad}") String url,
            @Value("${farmacia.delivery.external.entidad.authorization:}") String authorizationHeaderValue
    ) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(20))
                .build();
        this.url = url;
        this.authorizationHeaderValue = authorizationHeaderValue == null ? "" : authorizationHeaderValue.trim();
    }

    public ConsultarDataEntidadResult consultar(ConsultarDataEntidadRequest req) {
        if (req == null || req.tpDocumento() == null || req.nroDocumento() == null || req.nroDocumento().isBlank()) {
            return new ConsultarDataEntidadResult(false, null, null, "Debe enviar tpDocumento y nroDocumento", null);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        if (!authorizationHeaderValue.isBlank()) {
            headers.set("Authorization", authorizationHeaderValue);
        }
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(
                Map.of(
                        "tpDocumento", req.tpDocumento(),
                        "nroDocumento", req.nroDocumento().trim()
                ),
                headers
        );

        try {
            ResponseEntity<Object> res = restTemplate.exchange(url, HttpMethod.POST, entity, Object.class);
            Object body = res.getBody();

            Extraction ex = extractNombresApellidos(body);
            String message = extractMessage(body);
            boolean ok = ex.nombres != null || ex.apellidos != null;
            return new ConsultarDataEntidadResult(ok, ex.nombres, ex.apellidos, message, body);
        } catch (RestClientException e) {
            return new ConsultarDataEntidadResult(false, null, null, e.getMessage(), null);
        }
    }

    private static String extractMessage(Object body) {
        if (body instanceof Map<?, ?> m) {
            Object msg = findFirstByKey(m, Set.of("message", "mensaje", "msg", "descripcion", "description"));
            if (msg != null) return String.valueOf(msg);
        }
        return null;
    }

    private static Extraction extractNombresApellidos(Object body) {
        if (body == null) return new Extraction(null, null);

        Map<String, Object> flat = new LinkedHashMap<>();
        flattenToMap(body, flat, 0);

        String nombres = firstString(flat, Set.of("nombres", "nombre", "name", "first_name", "firstName"));
        String apellidos = firstString(flat, Set.of("apellidos", "apellido", "last_name", "lastName", "surname"));

        if (apellidos == null) {
            String a1 = firstString(flat, Set.of(
                    "apellidopaterno", "apellido_paterno", "paterno", "apepaterno", "ape_paterno", "apePaterno",
                    "apprimero", "ap_primero", "apPrimero"
            ));
            String a2 = firstString(flat, Set.of(
                    "apellidomaterno", "apellido_materno", "materno", "apematerno", "ape_materno", "apeMaterno",
                    "apsegundo", "ap_segundo", "apSegundo"
            ));
            if (a1 != null || a2 != null) {
                apellidos = String.join(" ", Arrays.asList(a1, a2).stream().filter(Objects::nonNull).toList()).trim();
                if (apellidos.isBlank()) apellidos = null;
            }
        }

        if (nombres == null) {
            String n1 = firstString(flat, Set.of("nombre1", "nombre_1", "primer_nombre", "primernombre"));
            String n2 = firstString(flat, Set.of("nombre2", "nombre_2", "segundo_nombre", "segundonombre"));
            if (n1 != null || n2 != null) {
                String merged = String.join(" ", Arrays.asList(n1, n2).stream().filter(Objects::nonNull).toList()).trim();
                if (!merged.isBlank()) nombres = merged;
            }
        }

        if (nombres == null) {
            String full = firstString(flat, Set.of("nombrecompleto", "nombre_completo", "full_name", "fullName"));
            if (full != null) {
                String trimmed = full.trim();
                if (!trimmed.isBlank()) {
                    nombres = trimmed;
                }
            }
        }

        return new Extraction(nombres, apellidos);
    }

    private static String firstString(Map<String, Object> flat, Set<String> keysLower) {
        for (Map.Entry<String, Object> e : flat.entrySet()) {
            String k = e.getKey().toLowerCase(Locale.ROOT);
            if (!keysLower.contains(k)) continue;
            Object v = e.getValue();
            if (v == null) continue;
            String s = String.valueOf(v).trim();
            if (!s.isBlank()) return s;
        }
        return null;
    }

    private static Object findFirstByKey(Map<?, ?> map, Set<String> keysLower) {
        for (Map.Entry<?, ?> e : map.entrySet()) {
            String k = String.valueOf(e.getKey()).toLowerCase(Locale.ROOT);
            if (keysLower.contains(k)) return e.getValue();
            Object v = e.getValue();
            if (v instanceof Map<?, ?> m2) {
                Object found = findFirstByKey(m2, keysLower);
                if (found != null) return found;
            } else if (v instanceof List<?> l) {
                for (Object it : l) {
                    if (it instanceof Map<?, ?> mm) {
                        Object found = findFirstByKey(mm, keysLower);
                        if (found != null) return found;
                    }
                }
            }
        }
        return null;
    }

    private static void flattenToMap(Object node, Map<String, Object> out, int depth) {
        if (node == null || depth > 6) return;
        if (node instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) {
                String key = String.valueOf(e.getKey());
                Object val = e.getValue();
                if (val instanceof Map<?, ?> || val instanceof List<?>) {
                    flattenToMap(val, out, depth + 1);
                } else {
                    out.put(key, val);
                }
            }
        } else if (node instanceof List<?> l) {
            for (Object it : l) flattenToMap(it, out, depth + 1);
        }
    }

    private record Extraction(String nombres, String apellidos) {}
}

