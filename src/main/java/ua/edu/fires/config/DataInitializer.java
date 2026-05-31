package ua.edu.fires.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ua.edu.fires.entity.FireData;
import ua.edu.fires.entity.Role;
import ua.edu.fires.entity.User;
import ua.edu.fires.entity.Video;
import ua.edu.fires.repository.FireDataRepository;
import ua.edu.fires.repository.RoleRepository;
import ua.edu.fires.repository.UserRepository;
import ua.edu.fires.repository.VideoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;
    private final FireDataRepository fireDataRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.initial-password}")
    private String adminInitialPassword;

    @Override
    public void run(String... args) {
        initRoles();
        initAdminUser();
        initSampleVideos();
        initSampleFireData();
        log.info("Data initialization completed");
    }

    private void initRoles() {
        createRoleIfNotExists("ROLE_USER", "Зареєстрований користувач");
        createRoleIfNotExists("ROLE_ADMIN", "Адміністратор");
    }

    private void createRoleIfNotExists(String name, String description) {
        if (!roleRepository.existsByName(name)) {
            roleRepository.save(new Role(name, description));
            log.info("Created role: {}", name);
        }
    }

    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode(adminInitialPassword));
            admin.setEmail("admin@firemonitor.ua");
            admin.setFullName("Системний адміністратор");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setIsActive(true);

            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));

            admin.addRole(adminRole);
            admin.addRole(userRole);

            userRepository.save(admin);
            log.info("Created admin user 'admin' with configured initial password");
        }
    }

    private void initSampleVideos() {
        User admin = getAdminUser().orElse(null);

        ensureVideo("Супутниковий моніторинг пожеж",
                "Огляд методів дистанційного зондування Землі для виявлення теплових аномалій та пожеж",
                "https://www.youtube.com/watch?v=example1",
                "https://img.youtube.com/vi/example1/hqdefault.jpg",
                412, true, admin, LocalDateTime.now().minusDays(10));

        ensureVideo("Технологія VIIRS: висока роздільна здатність",
                "Порівняння датчиків MODIS і VIIRS у виявленні лісових пожеж та теплових аномалій на territory України",
                "https://www.youtube.com/watch?v=example2",
                "https://img.youtube.com/vi/example2/hqdefault.jpg",
                536, true, admin, LocalDateTime.now().minusDays(7));

        ensureVideo("EFFIS: Європейська система моніторингу пожеж",
                "Як Copernicus/EFFIS моніторить лісові пожежі в Європі та країнах-сусідах включно з Україною",
                "https://www.youtube.com/watch?v=example3",
                "https://img.youtube.com/vi/example3/hqdefault.jpg",
                287, true, admin, LocalDateTime.now().minusDays(4));

        ensureVideo("Аналіз сезонності пожеж в Україні",
                "Статистичний аналіз даних про пожежі в Україні: сезонні піки, регіональні тренди та кореляції",
                "https://www.youtube.com/watch?v=example4",
                "https://img.youtube.com/vi/example4/hqdefault.jpg",
                645, true, admin, LocalDateTime.now().minusDays(2));
    }

    private void initSampleFireData() {
        if (fireDataRepository.count() == 0) {
            LocalDate today = LocalDate.now();

            createFireData(50.4501, 30.5234, today, "12:30", "MODIS", "high", 45.5);
            createFireData(50.5201, 30.6134, today, "14:15", "VIIRS_SNPP", "nominal", 32.1);
            createFireData(49.8397, 24.0297, today.minusDays(1), "09:45", "MODIS", "high", 67.8);
            createFireData(49.7520, 23.9890, today, "11:20", "VIIRS_NOAA20", "nominal", 28.4);
            createFireData(46.4825, 30.7233, today, "16:00", "MODIS", "nominal", 52.3);
            createFireData(46.3512, 30.6891, today.minusDays(1), "08:30", "VIIRS_SNPP", "low", 15.2);
            createFireData(49.9935, 36.2304, today, "13:45", "MODIS", "high", 89.1);
            createFireData(50.0123, 36.1987, today.minusDays(2), "10:00", "VIIRS_NOAA20", "nominal", 41.7);
            createFireData(48.4647, 35.0462, today, "15:30", "MODIS", "nominal", 38.9);
            createFireData(48.5201, 35.1234, today.minusDays(1), "17:00", "VIIRS_SNPP", "high", 72.4);
            createFireData(47.8388, 35.1396, today, "11:00", "MODIS", "high", 95.6);
            createFireData(49.5883, 34.5514, today.minusDays(1), "14:30", "VIIRS_SNPP", "nominal", 33.8);
            createFireData(51.4982, 31.2893, today, "09:15", "MODIS", "low", 18.3);
            createFireData(49.2331, 28.4682, today.minusDays(2), "16:45", "VIIRS_NOAA20", "nominal", 47.2);
            createFireData(48.6208, 22.2879, today, "12:00", "MODIS", "high", 56.9);

            log.info("Created 15 sample fire data records");
        }
    }

    private void ensureVideo(String title, String description, String videoUrl, String thumbnailUrl,
                             Integer durationSeconds, boolean isPublic, User uploadedBy, LocalDateTime createdAt) {
        if (videoRepository.existsByTitle(title)) return;

        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setVideoUrl(videoUrl);
        video.setThumbnailUrl(thumbnailUrl);
        video.setDurationSeconds(durationSeconds);
        video.setUploadedBy(uploadedBy);
        video.setIsPublic(isPublic);
        video.setCreatedAt(createdAt);
        videoRepository.save(video);
    }

    private Optional<User> getAdminUser() {
        return userRepository.findByUsername("admin");
    }

    private void createFireData(double lat, double lon, LocalDate date, String time,
                                String instrument, String confidence, double frp) {
        FireData fire = new FireData();
        fire.setLatitude(BigDecimal.valueOf(lat));
        fire.setLongitude(BigDecimal.valueOf(lon));
        fire.setAcqDate(date);
        fire.setAcqTime(LocalTime.parse(time));
        fire.setInstrument(instrument);
        fire.setConfidence(confidence);
        fire.setFrp(BigDecimal.valueOf(frp));
        fire.setBrightness(BigDecimal.valueOf(300 + Math.random() * 100));
        fire.setSatellite(instrument.contains("VIIRS") ? "Suomi NPP" : "Terra");
        fire.setDaynight("D");
        fire.setRegion("Україна");
        fire.setCreatedAt(LocalDateTime.now());
        fireDataRepository.save(fire);
    }
}
