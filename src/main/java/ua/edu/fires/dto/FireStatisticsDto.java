package ua.edu.fires.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FireStatisticsDto {

    private long totalFires;
    private Map<String, Long> firesByRegion;
    private Map<String, Long> firesByDate;
    private Map<String, Long> firesByInstrument;
}
