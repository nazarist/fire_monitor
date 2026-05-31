package ua.edu.fires.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.edu.fires.entity.FireData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FireDataRepository extends JpaRepository<FireData, Long> {

    List<FireData> findByAcqDateBetween(LocalDate startDate, LocalDate endDate);

    List<FireData> findByAcqDate(LocalDate date);

    List<FireData> findByInstrument(String instrument);

    List<FireData> findByConfidence(String confidence);

    long countByAcqDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT f FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "AND (:instrument IS NULL OR f.instrument = :instrument) " +
            "AND (:confidence IS NULL OR f.confidence = :confidence)")
    Page<FireData> findByFilters(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("instrument") String instrument,
            @Param("confidence") String confidence,
            Pageable pageable
    );

    @Query("SELECT f FROM FireData f WHERE f.latitude = :lat AND f.longitude = :lon AND f.acqDate = :date")
    List<FireData> findDuplicates(
            @Param("lat") BigDecimal latitude,
            @Param("lon") BigDecimal longitude,
            @Param("date") LocalDate date
    );

    @Query("SELECT COUNT(f) FROM FireData f WHERE f.acqDate = :date")
    long countByDate(@Param("date") LocalDate date);

    @Query("SELECT f.region, COUNT(f) FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "GROUP BY f.region ORDER BY COUNT(f) DESC")
    List<Object[]> countByRegion(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT f.acqDate, COUNT(f) FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "GROUP BY f.acqDate ORDER BY f.acqDate")
    List<Object[]> countByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT f.instrument, COUNT(f) FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "GROUP BY f.instrument")
    List<Object[]> countByInstrument(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    Page<FireData> findAllByOrderByAcqDateDescAcqTimeDesc(Pageable pageable);

    @Query(value = "SELECT TO_CHAR(acq_date, 'YYYY-MM') as month, COUNT(*) as cnt " +
            "FROM fire_data WHERE acq_date BETWEEN :startDate AND :endDate " +
            "GROUP BY TO_CHAR(acq_date, 'YYYY-MM') ORDER BY month",
            nativeQuery = true)
    List<Object[]> countByMonth(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT f.confidence, COUNT(f) FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "GROUP BY f.confidence")
    List<Object[]> countByConfidence(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT f FROM FireData f WHERE f.acqDate BETWEEN :startDate AND :endDate " +
            "AND (:instrument IS NULL OR f.instrument = :instrument) " +
            "AND (:confidence IS NULL OR f.confidence = :confidence) " +
            "ORDER BY f.acqDate DESC, f.acqTime DESC")
    List<FireData> findByFiltersForMap(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("instrument") String instrument,
            @Param("confidence") String confidence,
            Pageable pageable
    );

    @Query("SELECT f.latitude, f.longitude, f.acqDate FROM FireData f " +
            "WHERE f.acqDate BETWEEN :startDate AND :endDate")
    List<Object[]> findExistingCoordinatesForDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
