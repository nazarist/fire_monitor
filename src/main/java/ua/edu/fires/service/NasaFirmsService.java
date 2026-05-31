package ua.edu.fires.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import ua.edu.fires.dto.SyncResult;
import ua.edu.fires.entity.FireData;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NasaFirmsService {

    @Value("${nasa.firms.api-key}")
    private String apiKey;

    @Value("${nasa.firms.base-url:https://firms.modaps.eosdis.nasa.gov}")
    private String baseUrl;

    private final RestTemplate restTemplate;
    private final FireDataService fireDataService;

    private static final String UKRAINE_BBOX = "22.0,44.0,40.5,52.5";
    private static final int RETRY_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 2000;

    public SyncResult syncFireData(int days) {
        SyncResult result = new SyncResult();
        List<FireData> allFires = new ArrayList<>();

        try {
            List<FireData> modisData = fetchModisData(days);
            allFires.addAll(modisData);
            log.info("Fetched {} MODIS records", modisData.size());
        } catch (Exception e) {
            log.error("Failed to fetch MODIS data: {}", e.getMessage());
            result.addError("MODIS: " + e.getMessage());
        }

        try {
            List<FireData> viirsSnoaaData = fetchViirsData("VIIRS_SNPP_NRT", days);
            allFires.addAll(viirsSnoaaData);
            log.info("Fetched {} VIIRS SNPP records", viirsSnoaaData.size());
        } catch (Exception e) {
            log.error("Failed to fetch VIIRS SNPP data: {}", e.getMessage());
            result.addError("VIIRS_SNPP: " + e.getMessage());
        }

        try {
            List<FireData> viirsNoaa20Data = fetchViirsData("VIIRS_NOAA20_NRT", days);
            allFires.addAll(viirsNoaa20Data);
            log.info("Fetched {} VIIRS NOAA-20 records", viirsNoaa20Data.size());
        } catch (Exception e) {
            log.error("Failed to fetch VIIRS NOAA-20 data: {}", e.getMessage());
            result.addError("VIIRS_NOAA20: " + e.getMessage());
        }

        result.setTotalFetched(allFires.size());

        int saved = fireDataService.saveNonDuplicates(allFires);
        result.setSaved(saved);
        result.setDuplicates(allFires.size() - saved);
        result.setSyncTime(LocalDateTime.now());

        log.info("Sync completed: fetched={}, saved={}, duplicates={}",
                result.getTotalFetched(), result.getSaved(), result.getDuplicates());

        return result;
    }

    private List<FireData> fetchModisData(int days) {
        String url = String.format("%s/api/area/csv/%s/MODIS_NRT/%s/%d",
                baseUrl, apiKey, UKRAINE_BBOX, days);
        return fetchAndParseCsv(url, "MODIS");
    }

    private List<FireData> fetchViirsData(String source, int days) {
        String url = String.format("%s/api/area/csv/%s/%s/%s/%d",
                baseUrl, apiKey, source, UKRAINE_BBOX, days);
        return fetchAndParseCsv(url, source.contains("SNPP") ? "VIIRS_SNPP" : "VIIRS_NOAA20");
    }

    private List<FireData> fetchAndParseCsv(String url, String instrument) {
        String csvData = fetchWithRetry(url);
        return parseCsvData(csvData, instrument);
    }

    private String fetchWithRetry(String url) {
        Exception lastException = null;
        for (int attempt = 1; attempt <= RETRY_ATTEMPTS; attempt++) {
            try {
                return restTemplate.getForObject(url, String.class);
            } catch (RestClientException e) {
                lastException = e;
                log.warn("Attempt {} failed: {}", attempt, e.getMessage());
                if (attempt < RETRY_ATTEMPTS) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted during retry", ie);
                    }
                }
            }
        }
        throw new RuntimeException("Failed after " + RETRY_ATTEMPTS + " attempts", lastException);
    }

    private List<FireData> parseCsvData(String csvData, String instrument) {
        List<FireData> fires = new ArrayList<>();
        if (csvData == null || csvData.isBlank()) {
            return fires;
        }

        try (CSVReader reader = new CSVReader(new StringReader(csvData))) {
            List<String[]> rows = reader.readAll();
            if (rows.isEmpty()) return fires;

            String[] headers = rows.get(0);
            int latIdx = findIndex(headers, "latitude");
            int lonIdx = findIndex(headers, "longitude");
            int brightnessIdx = findIndex(headers, "brightness", "bright_ti4");
            int scanIdx = findIndex(headers, "scan");
            int trackIdx = findIndex(headers, "track");
            int acqDateIdx = findIndex(headers, "acq_date");
            int acqTimeIdx = findIndex(headers, "acq_time");
            int satelliteIdx = findIndex(headers, "satellite");
            int confidenceIdx = findIndex(headers, "confidence");
            int versionIdx = findIndex(headers, "version");
            int brightT31Idx = findIndex(headers, "bright_t31", "bright_ti5");
            int frpIdx = findIndex(headers, "frp");
            int daynightIdx = findIndex(headers, "daynight");

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                try {
                    FireData fire = new FireData();
                    fire.setLatitude(new BigDecimal(row[latIdx]));
                    fire.setLongitude(new BigDecimal(row[lonIdx]));

                    if (brightnessIdx >= 0 && brightnessIdx < row.length && !row[brightnessIdx].isEmpty()) {
                        fire.setBrightness(new BigDecimal(row[brightnessIdx]));
                    }
                    if (scanIdx >= 0 && scanIdx < row.length && !row[scanIdx].isEmpty()) {
                        fire.setScan(new BigDecimal(row[scanIdx]));
                    }
                    if (trackIdx >= 0 && trackIdx < row.length && !row[trackIdx].isEmpty()) {
                        fire.setTrack(new BigDecimal(row[trackIdx]));
                    }

                    fire.setAcqDate(LocalDate.parse(row[acqDateIdx], dateFormatter));

                    if (acqTimeIdx >= 0 && acqTimeIdx < row.length && !row[acqTimeIdx].isEmpty()) {
                        String timeStr = row[acqTimeIdx];
                        if (timeStr.length() == 4) {
                            timeStr = timeStr.substring(0, 2) + ":" + timeStr.substring(2);
                        }
                        fire.setAcqTime(LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm")));
                    }

                    if (satelliteIdx >= 0 && satelliteIdx < row.length) {
                        fire.setSatellite(row[satelliteIdx]);
                    }

                    fire.setInstrument(instrument);

                    if (confidenceIdx >= 0 && confidenceIdx < row.length) {
                        fire.setConfidence(row[confidenceIdx]);
                    }
                    if (versionIdx >= 0 && versionIdx < row.length) {
                        fire.setVersion(row[versionIdx]);
                    }
                    if (brightT31Idx >= 0 && brightT31Idx < row.length && !row[brightT31Idx].isEmpty()) {
                        fire.setBrightT31(new BigDecimal(row[brightT31Idx]));
                    }
                    if (frpIdx >= 0 && frpIdx < row.length && !row[frpIdx].isEmpty()) {
                        fire.setFrp(new BigDecimal(row[frpIdx]));
                    }
                    if (daynightIdx >= 0 && daynightIdx < row.length) {
                        fire.setDaynight(row[daynightIdx]);
                    }

                    fire.setRegion(determineRegion(fire.getLatitude(), fire.getLongitude()));
                    fire.setCreatedAt(LocalDateTime.now());

                    fires.add(fire);
                } catch (Exception e) {
                    log.warn("Failed to parse row {}: {}", i, e.getMessage());
                }
            }
        } catch (IOException | CsvException e) {
            log.error("Failed to parse CSV data: {}", e.getMessage());
        }

        return fires;
    }

    private int findIndex(String[] headers, String... names) {
        for (String name : names) {
            for (int i = 0; i < headers.length; i++) {
                if (headers[i].equalsIgnoreCase(name)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private String determineRegion(BigDecimal lat, BigDecimal lon) {
        double la = lat.doubleValue();
        double lo = lon.doubleValue();

        if (la < 44.0 || la > 52.5 || lo < 22.0 || lo > 40.5) {
            return "Поза межами України";
        }

        if (la >= 50.20 && la <= 50.60 && lo >= 30.25 && lo <= 30.85) return "м. Київ";
        if (la >= 44.45 && la <= 46.25 && lo >= 32.45 && lo <= 36.65) return "АР Крим";
        if (la >= 47.85 && la <= 49.05 && lo >= 22.15 && lo <= 24.65) return "Закарпатська";
        if (la >= 49.10 && la <= 50.65 && lo >= 22.60 && lo <= 25.20) return "Львівська";
        if (la >= 47.75 && la <= 49.25 && lo >= 23.65 && lo <= 25.30) return "Івано-Франківська";
        if (la >= 47.70 && la <= 48.90 && lo >= 24.80 && lo <= 26.90) return "Чернівецька";
        if (la >= 49.00 && la <= 50.20 && lo >= 25.00 && lo <= 26.90) return "Тернопільська";
        if (la >= 50.40 && la <= 52.25 && lo >= 23.60 && lo <= 26.00) return "Волинська";
        if (la >= 50.05 && la <= 51.85 && lo >= 25.10 && lo <= 27.40) return "Рівненська";
        if (la >= 48.65 && la <= 50.30 && lo >= 26.10 && lo <= 28.05) return "Хмельницька";
        if (la >= 48.15 && la <= 49.55 && lo >= 27.10 && lo <= 30.40) return "Вінницька";
        if (la >= 49.60 && la <= 51.90 && lo >= 27.40 && lo <= 30.80) return "Житомирська";
        if (la >= 50.30 && la <= 52.40 && lo >= 30.25 && lo <= 34.00) return "Чернігівська";
        if (la >= 49.20 && la <= 51.60 && lo >= 29.20 && lo <= 32.65) return "Київська";
        if (la >= 48.55 && la <= 50.15 && lo >= 30.55 && lo <= 33.15) return "Черкаська";
        if (la >= 47.45 && la <= 49.45 && lo >= 30.10 && lo <= 34.10) return "Кіровоградська";
        if (la >= 50.20 && la <= 52.40 && lo >= 32.90 && lo <= 35.40) return "Сумська";
        if (la >= 48.50 && la <= 50.75 && lo >= 32.45 && lo <= 35.90) return "Полтавська";
        if (la >= 49.00 && la <= 50.40 && lo >= 35.40 && lo <= 37.90) return "Харківська";
        if (la >= 48.10 && la <= 50.10 && lo >= 37.90 && lo <= 40.25) return "Луганська";
        if (la >= 47.00 && la <= 49.25 && lo >= 36.45 && lo <= 39.10) return "Донецька";
        if (la >= 47.00 && la <= 49.25 && lo >= 33.40 && lo <= 36.85) return "Дніпропетровська";
        if (la >= 46.00 && la <= 48.55 && lo >= 34.45 && lo <= 37.20) return "Запорізька";
        if (la >= 45.50 && la <= 47.60 && lo >= 32.55 && lo <= 35.05) return "Херсонська";
        if (la >= 46.20 && la <= 48.10 && lo >= 30.40 && lo <= 33.05) return "Миколаївська";
        if (la >= 45.15 && la <= 48.00 && lo >= 28.50 && lo <= 32.10) return "Одеська";

        return "Україна";
    }
}
