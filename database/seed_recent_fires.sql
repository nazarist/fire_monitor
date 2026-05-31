BEGIN;

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    50.450100, 30.523400, 348.20, 1.10, 1.00, CURRENT_DATE, TIME '12:30:00',
    'Terra', 'MODIS', 'high', '6.1NRT', 295.40, 45.50, 'D', 'Україна', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 50.450100 AND longitude = 30.523400 AND acq_date = CURRENT_DATE
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    49.993500, 36.230400, 356.70, 1.20, 1.10, CURRENT_DATE, TIME '13:45:00',
    'Terra', 'MODIS', 'high', '6.1NRT', 301.10, 89.10, 'D', 'Україна', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 49.993500 AND longitude = 36.230400 AND acq_date = CURRENT_DATE
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    48.464700, 35.046200, 332.90, 0.90, 0.80, CURRENT_DATE, TIME '15:30:00',
    'Terra', 'MODIS', 'nominal', '6.1NRT', 289.80, 38.90, 'D', 'Україна', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 48.464700 AND longitude = 35.046200 AND acq_date = CURRENT_DATE
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    46.482500, 30.723300, 341.10, 1.00, 0.90, CURRENT_DATE, TIME '16:00:00',
    'Terra', 'MODIS', 'nominal', '6.1NRT', 292.70, 52.30, 'D', 'Україна', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 46.482500 AND longitude = 30.723300 AND acq_date = CURRENT_DATE
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    50.520100, 30.613400, 319.40, 0.80, 0.70, CURRENT_DATE - INTERVAL '1 day', TIME '14:15:00',
    'Suomi NPP', 'VIIRS_SNPP', 'nominal', '2.0NRT', 286.20, 32.10, 'D', 'Україна', NOW() - INTERVAL '1 day'
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 50.520100 AND longitude = 30.613400 AND acq_date = CURRENT_DATE - INTERVAL '1 day'
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    49.752000, 23.989000, 324.80, 0.70, 0.60, CURRENT_DATE - INTERVAL '1 day', TIME '11:20:00',
    'NOAA-20', 'VIIRS_NOAA20', 'nominal', '2.0NRT', 284.90, 28.40, 'D', 'Україна', NOW() - INTERVAL '1 day'
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 49.752000 AND longitude = 23.989000 AND acq_date = CURRENT_DATE - INTERVAL '1 day'
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    48.620800, 22.287900, 347.60, 1.00, 0.90, CURRENT_DATE - INTERVAL '2 days', TIME '12:00:00',
    'Terra', 'MODIS', 'high', '6.1NRT', 293.50, 56.90, 'D', 'Україна', NOW() - INTERVAL '2 days'
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 48.620800 AND longitude = 22.287900 AND acq_date = CURRENT_DATE - INTERVAL '2 days'
);

INSERT INTO fire_data (
    latitude, longitude, brightness, scan, track, acq_date, acq_time,
    satellite, instrument, confidence, version, brightt31, frp, daynight, region, created_at
)
SELECT
    51.498200, 31.289300, 309.20, 0.60, 0.60, CURRENT_DATE - INTERVAL '3 days', TIME '09:15:00',
    'Terra', 'MODIS', 'low', '6.1NRT', 281.30, 18.30, 'D', 'Україна', NOW() - INTERVAL '3 days'
WHERE NOT EXISTS (
    SELECT 1 FROM fire_data
    WHERE latitude = 51.498200 AND longitude = 31.289300 AND acq_date = CURRENT_DATE - INTERVAL '3 days'
);

COMMIT;
