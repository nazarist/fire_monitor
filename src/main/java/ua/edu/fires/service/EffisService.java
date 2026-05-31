package ua.edu.fires.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ua.edu.fires.dto.SyncResult;
import ua.edu.fires.entity.FireData;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EffisService {

    private final RestTemplate restTemplate;
    private final FireDataService fireDataService;

    private static final String EFFIS_URL =
            "https://effis.jrc.ec.europa.eu/arcgis/rest/services/EFFIS_VIIRS/FeatureServer/0/query" +
            "?where=1%3D1&geometry=22.0%2C44.0%2C40.5%2C52.5&geometryType=esriGeometryEnvelope" +
            "&spatialRel=esriSpatialRelIntersects&outFields=*&f=json";

    public SyncResult syncEffisData() {
        SyncResult result = new SyncResult();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(EFFIS_URL, Map.class);
            if (response == null) {
                result.addError("Empty response from EFFIS");
                return result;
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> features = (List<Map<String, Object>>) response.get("features");
            if (features == null) {
                log.info("No EFFIS features returned");
                return result;
            }

            List<FireData> fires = new ArrayList<>();
            for (Map<String, Object> feature : features) {
                try {
                    FireData fire = parseEffisFeature(feature);
                    if (fire != null) fires.add(fire);
                } catch (Exception e) {
                    log.warn("Failed to parse EFFIS feature: {}", e.getMessage());
                }
            }

            result.setTotalFetched(fires.size());
            int saved = fireDataService.saveNonDuplicates(fires);
            result.setSaved(saved);
            result.setDuplicates(fires.size() - saved);
            log.info("EFFIS sync: fetched={}, saved={}, duplicates={}", fires.size(), saved, fires.size() - saved);

        } catch (Exception e) {
            log.error("EFFIS sync failed: {}", e.getMessage());
            result.addError(e.getMessage());
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private FireData parseEffisFeature(Map<String, Object> feature) {
        Map<String, Object> geometry = (Map<String, Object>) feature.get("geometry");
        Map<String, Object> attrs = (Map<String, Object>) feature.get("attributes");
        if (geometry == null || attrs == null) return null;

        FireData fire = new FireData();
        fire.setLatitude(BigDecimal.valueOf(((Number) geometry.get("y")).doubleValue()));
        fire.setLongitude(BigDecimal.valueOf(((Number) geometry.get("x")).doubleValue()));
        fire.setInstrument("EFFIS_VIIRS");
        fire.setSatellite("EFFIS/Copernicus");
        fire.setConfidence("nominal");
        fire.setDaynight("D");
        fire.setRegion("Україна");
        fire.setCreatedAt(LocalDateTime.now());

        Object acqTimestamp = attrs.get("acq_date");
        if (acqTimestamp == null) acqTimestamp = attrs.get("acqdate");
        if (acqTimestamp instanceof Number) {
            try {
                LocalDate date = Instant.ofEpochMilli(((Number) acqTimestamp).longValue())
                        .atZone(ZoneOffset.UTC).toLocalDate();
                fire.setAcqDate(date);
            } catch (Exception e) {
                fire.setAcqDate(LocalDate.now());
            }
        } else {
            fire.setAcqDate(LocalDate.now());
        }
        fire.setAcqTime(LocalTime.now());

        Object frp = attrs.get("frp");
        if (frp instanceof Number) fire.setFrp(BigDecimal.valueOf(((Number) frp).doubleValue()));

        Object brightness = attrs.get("brightness");
        if (brightness instanceof Number) fire.setBrightness(BigDecimal.valueOf(((Number) brightness).doubleValue()));

        return fire;
    }
}
