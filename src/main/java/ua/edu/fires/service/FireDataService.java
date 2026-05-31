package ua.edu.fires.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fires.dto.FireStatisticsDto;
import ua.edu.fires.entity.FireData;
import ua.edu.fires.repository.FireDataRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FireDataService {

    private static final int MAP_MAX_RECORDS = 5000;

    private final FireDataRepository fireDataRepository;

    @Transactional(readOnly = true)
    public Page<FireData> getAllFires(Pageable pageable) {
        return fireDataRepository.findAllByOrderByAcqDateDescAcqTimeDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<FireData> getFireById(Long id) {
        return fireDataRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<FireData> getFiresByDateRange(LocalDate startDate, LocalDate endDate) {
        return fireDataRepository.findByAcqDateBetween(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public Page<FireData> getFilteredFires(LocalDate startDate, LocalDate endDate,
                                            String instrument, String confidence,
                                            Pageable pageable) {
        return fireDataRepository.findByFilters(startDate, endDate, instrument, confidence, pageable);
    }

    @Transactional
    public FireData saveFire(FireData fireData) {
        return fireDataRepository.save(fireData);
    }

    @Transactional
    public List<FireData> saveAllFires(List<FireData> fires) {
        return fireDataRepository.saveAll(fires);
    }

    @Transactional(readOnly = true)
    public boolean isDuplicate(FireData fireData) {
        return !fireDataRepository.findDuplicates(
                fireData.getLatitude(),
                fireData.getLongitude(),
                fireData.getAcqDate()
        ).isEmpty();
    }

    @Transactional
    public int saveNonDuplicates(List<FireData> fires) {
        if (fires.isEmpty()) return 0;

        LocalDate minDate = fires.stream().map(FireData::getAcqDate).min(Comparator.naturalOrder()).orElseThrow();
        LocalDate maxDate = fires.stream().map(FireData::getAcqDate).max(Comparator.naturalOrder()).orElseThrow();

        Set<String> existing = fireDataRepository.findExistingCoordinatesForDateRange(minDate, maxDate)
                .stream()
                .map(row -> coordKey((BigDecimal) row[0], (BigDecimal) row[1], (LocalDate) row[2]))
                .collect(Collectors.toSet());

        List<FireData> newFires = fires.stream()
                .filter(f -> !existing.contains(coordKey(f.getLatitude(), f.getLongitude(), f.getAcqDate())))
                .collect(Collectors.toList());

        if (!newFires.isEmpty()) {
            fireDataRepository.saveAll(newFires);
        }
        return newFires.size();
    }

    @Transactional(readOnly = true)
    public FireStatisticsDto getStatistics(LocalDate startDate, LocalDate endDate) {
        FireStatisticsDto stats = new FireStatisticsDto();

        stats.setTotalFires(fireDataRepository.countByAcqDateBetween(startDate, endDate));

        List<Object[]> byRegion = fireDataRepository.countByRegion(startDate, endDate);
        Map<String, Long> regionStats = new HashMap<>();
        for (Object[] row : byRegion) {
            String region = (String) row[0];
            Long count = (Long) row[1];
            if (region != null) regionStats.put(region, count);
        }
        stats.setFiresByRegion(regionStats);

        List<Object[]> byDate = fireDataRepository.countByDateRange(startDate, endDate);
        Map<String, Long> dateStats = new HashMap<>();
        for (Object[] row : byDate) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            dateStats.put(date.toString(), count);
        }
        stats.setFiresByDate(dateStats);

        List<Object[]> byInstrument = fireDataRepository.countByInstrument(startDate, endDate);
        Map<String, Long> instrumentStats = new HashMap<>();
        for (Object[] row : byInstrument) {
            String instrument = (String) row[0];
            Long count = (Long) row[1];
            if (instrument != null) instrumentStats.put(instrument, count);
        }
        stats.setFiresByInstrument(instrumentStats);

        return stats;
    }

    @Transactional(readOnly = true)
    public long getTodayFiresCount() {
        return fireDataRepository.countByDate(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public long getTotalFiresCount() {
        return fireDataRepository.count();
    }

    @Transactional(readOnly = true)
    public List<FireData> getFiresForMap(LocalDate startDate, LocalDate endDate,
                                          String instrument, String confidence) {
        return fireDataRepository.findByFiltersForMap(
                startDate, endDate, instrument, confidence,
                PageRequest.of(0, MAP_MAX_RECORDS));
    }

    private static String coordKey(BigDecimal lat, BigDecimal lon, LocalDate date) {
        return lat.setScale(6, RoundingMode.HALF_UP) + ","
                + lon.setScale(6, RoundingMode.HALF_UP) + "," + date;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getMonthlyTrend(LocalDate startDate, LocalDate endDate) {
        List<Object[]> rows = fireDataRepository.countByMonth(startDate, endDate);
        Map<String, Long> result = new java.util.LinkedHashMap<>();
        for (Object[] row : rows) {
            String month = row[0].toString();
            Long count = (Long) row[1];
            result.put(month, count);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getFiresByConfidence(LocalDate startDate, LocalDate endDate) {
        List<Object[]> rows = fireDataRepository.countByConfidence(startDate, endDate);
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            String confidence = (String) row[0];
            Long count = (Long) row[1];
            if (confidence != null) result.put(confidence, count);
        }
        return result;
    }
}
