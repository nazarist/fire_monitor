package ua.edu.fires.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "fire_data",
        indexes = {
                @Index(name = "idx_fire_acq_date", columnList = "acqDate"),
                @Index(name = "idx_fire_confidence", columnList = "confidence"),
                @Index(name = "idx_fire_instrument", columnList = "instrument"),
                @Index(name = "idx_fire_coordinates", columnList = "latitude, longitude")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_fire_lat_lon_date",
                        columnNames = {"latitude", "longitude", "acqDate"})
        }
)
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
@AllArgsConstructor
public class FireData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(precision = 10, scale = 2)
    private BigDecimal brightness;

    @Column(precision = 5, scale = 2)
    private BigDecimal scan;

    @Column(precision = 5, scale = 2)
    private BigDecimal track;

    @Column(nullable = false)
    private LocalDate acqDate;

    private LocalTime acqTime;

    @Column(length = 20)
    private String satellite;

    @Column(length = 20)
    private String instrument;

    @Column(length = 10)
    private String confidence;

    @Column(length = 10)
    private String version;

    @Column(precision = 10, scale = 2)
    private BigDecimal brightT31;

    @Column(precision = 10, scale = 2)
    private BigDecimal frp;

    @Column(length = 1)
    private String daynight;

    @Column(length = 100)
    private String region;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
