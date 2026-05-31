package ua.edu.fires.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ua.edu.fires.dto.SyncResult;
import ua.edu.fires.service.EffisService;
import ua.edu.fires.service.NasaFirmsService;

@Component
@RequiredArgsConstructor
@Slf4j
public class FireDataSyncScheduler {

    private final NasaFirmsService nasaFirmsService;
    private final EffisService effisService;

    @Scheduled(cron = "0 0 */4 * * *")
    public void syncFireData() {
        log.info("Starting scheduled fire data synchronization (NASA FIRMS + EFFIS)...");

        try {
            SyncResult nasa = nasaFirmsService.syncFireData(1);
            log.info("NASA FIRMS sync: fetched={}, saved={}, duplicates={}",
                    nasa.getTotalFetched(), nasa.getSaved(), nasa.getDuplicates());
            if (nasa.hasErrors()) log.warn("NASA FIRMS errors: {}", nasa.getErrors());
        } catch (Exception e) {
            log.error("NASA FIRMS sync failed: {}", e.getMessage(), e);
        }

        try {
            SyncResult effis = effisService.syncEffisData();
            log.info("EFFIS sync: fetched={}, saved={}, duplicates={}",
                    effis.getTotalFetched(), effis.getSaved(), effis.getDuplicates());
        } catch (Exception e) {
            log.error("EFFIS sync failed: {}", e.getMessage(), e);
        }
    }
}
