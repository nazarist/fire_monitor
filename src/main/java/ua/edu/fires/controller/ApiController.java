package ua.edu.fires.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.edu.fires.dto.SyncResult;
import ua.edu.fires.entity.FireData;
import ua.edu.fires.service.EffisService;
import ua.edu.fires.service.FireDataService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final FireDataService fireDataService;
    private final EffisService effisService;

    @GetMapping("/fires")
    public ResponseEntity<List<Map<String, Object>>> getFiresForMap(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String instrument,
            @RequestParam(required = false) String confidence) {

        LocalDate start = parseDate(startDate, LocalDate.now().minusDays(7));
        LocalDate end = parseDate(endDate, LocalDate.now());

        List<FireData> fires = fireDataService.getFiresForMap(start, end, instrument, confidence);

        List<Map<String, Object>> result = fires.stream()
                .map(fire -> Map.<String, Object>of(
                        "id", fire.getId(),
                        "lat", fire.getLatitude(),
                        "lng", fire.getLongitude(),
                        "date", fire.getAcqDate().toString(),
                        "time", fire.getAcqTime() != null ? fire.getAcqTime().toString() : "",
                        "confidence", fire.getConfidence() != null ? fire.getConfidence() : "",
                        "instrument", fire.getInstrument() != null ? fire.getInstrument() : "",
                        "frp", fire.getFrp() != null ? fire.getFrp() : 0,
                        "brightness", fire.getBrightness() != null ? fire.getBrightness() : 0
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/analytics/monthly")
    public ResponseEntity<Map<String, Long>> getMonthlyTrend(
            @RequestParam(defaultValue = "12") int months) {
        LocalDate today = LocalDate.now();
        return ResponseEntity.ok(fireDataService.getMonthlyTrend(today.minusMonths(months), today));
    }

    @GetMapping("/analytics/confidence")
    public ResponseEntity<Map<String, Long>> getConfidenceStats(
            @RequestParam(defaultValue = "30") int days) {
        LocalDate today = LocalDate.now();
        return ResponseEntity.ok(fireDataService.getFiresByConfidence(today.minusDays(days), today));
    }

    @PostMapping("/admin/sync-effis")
    public ResponseEntity<Map<String, Object>> syncEffis() {
        SyncResult result = effisService.syncEffisData();
        return ResponseEntity.ok(Map.of(
                "fetched", result.getTotalFetched(),
                "saved", result.getSaved(),
                "duplicates", result.getDuplicates(),
                "errors", result.getErrors()
        ));
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.isBlank()) return fallback;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return fallback;
        }
    }
}
