package com.example.pgsearch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.*;

@Service
@Profile("seed")
public class SeedService implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(SeedService.class);

    private static final int VEHICLE_COUNT    = 10_000;
    private static final int BATCH_SIZE       = 500;
    private static final double USED_RATIO    = 0.30;
    private static final double CERT_OF_TOTAL = 0.15;
    private static final int OPTIONS_MIN      = 30;
    private static final int OPTIONS_MAX      = 50;
    private static final int MEDIA_MIN        = 20;
    private static final int MEDIA_MAX        = 30;

    private final JdbcTemplate jdbc;
    private final EmbeddingService embeddings;
    private final GmCatalog catalog;
    private final ApplicationContext ctx;
    private final ObjectMapper mapper;

    public SeedService(JdbcTemplate jdbc, EmbeddingService embeddings, GmCatalog catalog,
                       ApplicationContext ctx, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.embeddings = embeddings;
        this.catalog = catalog;
        this.ctx = ctx;
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) throws Exception {
        long start = System.currentTimeMillis();
        log.info("Seed start");

        Long existing = jdbc.queryForObject("SELECT count(*) FROM vehicles", Long.class);
        if (existing != null && existing > 0) {
            log.warn("vehicles table already has {} rows; skipping seed", existing);
            exit(0);
            return;
        }

        Faker faker = new Faker(new Random(42L));
        List<Long> dealerIds = jdbc.queryForList("SELECT dealer_id FROM dealers ORDER BY dealer_id", Long.class);
        List<Long> optionIds = jdbc.queryForList("SELECT option_id FROM vehicle_options ORDER BY option_id", Long.class);
        if (dealerIds.isEmpty() || optionIds.isEmpty()) {
            throw new IllegalStateException("reference data missing (dealers or options)");
        }

        List<VehicleRow> rows = new ArrayList<>(VEHICLE_COUNT);
        Random rng = new Random(1337L);
        Set<String> vins = new HashSet<>(VEHICLE_COUNT);

        int certTarget = (int) Math.round(VEHICLE_COUNT * CERT_OF_TOTAL);
        int usedTarget = (int) Math.round(VEHICLE_COUNT * USED_RATIO);
        int certAssigned = 0;
        int usedAssigned = 0;

        for (int i = 0; i < VEHICLE_COUNT; i++) {
            CatalogEntry cat = catalog.entries().get(rng.nextInt(catalog.entries().size()));

            String vin;
            do { vin = randomVin(rng); } while (!vins.add(vin));

            boolean isUsed = usedAssigned < usedTarget;
            // Weight USED assignment so we hit the target within the loop
            if (isUsed && rng.nextDouble() > (double) (usedTarget - usedAssigned) / (VEHICLE_COUNT - i)) {
                isUsed = false;
            }

            String vehicleType;
            if (!isUsed) {
                vehicleType = "NEW";
            } else {
                usedAssigned++;
                if (certAssigned < certTarget) {
                    vehicleType = "CERTIFIED_USED";
                    certAssigned++;
                } else {
                    vehicleType = "USED";
                }
            }

            int year = vehicleType.equals("NEW")
                    ? 2024 + rng.nextInt(3)                 // 2024..2026
                    : 2016 + rng.nextInt(8);                // 2016..2023
            int mileage = vehicleType.equals("NEW")
                    ? rng.nextInt(50)
                    : 15_000 + rng.nextInt(120_000);

            String trim = cat.trims().get(rng.nextInt(cat.trims().size()));
            String fuel = cat.fuelTypes().get(rng.nextInt(cat.fuelTypes().size()));
            String dt = cat.drivetrains().get(rng.nextInt(cat.drivetrains().size()));
            String trans = cat.transmissions().get(rng.nextInt(cat.transmissions().size()));
            String extColor = catalog.exteriorColors().get(rng.nextInt(catalog.exteriorColors().size()));
            String intColor = catalog.interiorColors().get(rng.nextInt(catalog.interiorColors().size()));

            int msrp = cat.msrpMin() + rng.nextInt(Math.max(1, cat.msrpMax() - cat.msrpMin()));
            double depreciation = vehicleType.equals("NEW") ? 0.0
                    : Math.min(0.55, 0.08 * (2026 - year) + rng.nextDouble() * 0.05);
            BigDecimal msrpBd   = BigDecimal.valueOf(msrp);
            BigDecimal netPrice = msrpBd.multiply(BigDecimal.valueOf(1 - depreciation))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal stdPrice = msrpBd.multiply(BigDecimal.valueOf(0.98))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal invoice  = msrpBd.multiply(BigDecimal.valueOf(0.92))
                    .setScale(2, RoundingMode.HALF_UP);

            String engine = switch (fuel) {
                case "Electric" -> "Ultium Dual-Motor";
                case "Diesel"   -> "Duramax 3.0L I6 Turbo-Diesel";
                case "Hybrid"   -> "2.5L Hybrid I4";
                default         -> rng.nextBoolean() ? "5.3L V8 EcoTec3" : "2.7L Turbo I4";
            };

            int cyl = switch (engine) {
                case "Ultium Dual-Motor" -> 0;
                case "Duramax 3.0L I6 Turbo-Diesel" -> 6;
                case "2.5L Hybrid I4", "2.7L Turbo I4" -> 4;
                default -> 8;
            };
            int hp = 180 + rng.nextInt(400);
            int mpgCity = fuel.equals("Electric") ? 110 + rng.nextInt(20) : 14 + rng.nextInt(18);
            int mpgHwy  = fuel.equals("Electric") ? 100 + rng.nextInt(20) : 20 + rng.nextInt(18);

            Long dealerId = dealerIds.get(rng.nextInt(dealerIds.size()));
            String description = buildDescription(cat, trim, year, extColor, fuel, dt, faker);

            VehicleRow r = new VehicleRow();
            r.id = (long) (i + 1);
            r.vin = vin;
            r.vehicleType = vehicleType;
            r.make = cat.make();
            r.model = cat.model();
            r.trim = trim;
            r.year = (short) year;
            r.bodyStyle = cat.bodyStyle();
            r.exteriorColor = extColor;
            r.interiorColor = intColor;
            r.drivetrain = dt;
            r.transmission = trans;
            r.fuelType = fuel;
            r.engine = engine;
            r.mileage = mileage;
            r.mpgCity = (short) mpgCity;
            r.mpgHwy = (short) mpgHwy;
            r.doors = (short) cat.doors();
            r.seating = (short) cat.seating();
            r.cylinders = (short) cyl;
            r.horsepower = (short) hp;
            r.conditionGrade = vehicleType.equals("NEW") ? "New"
                    : (new String[]{"Excellent","Very Good","Good","Fair"})[rng.nextInt(4)];
            r.titleStatus = vehicleType.equals("NEW") ? "Clean"
                    : (rng.nextDouble() < 0.95 ? "Clean" : "Salvage");
            r.accidentCount = (short) (vehicleType.equals("NEW") ? 0 : rng.nextInt(3));
            r.previousOwners = (short) (vehicleType.equals("NEW") ? 0 : 1 + rng.nextInt(3));
            r.dealerId = dealerId;
            r.description = description;
            r.attributesJson = buildAttributesJson(hp, cyl, fuel, faker, rng);
            r.netPrice = netPrice;
            r.stdPrice = stdPrice;
            r.msrp = msrpBd;
            r.invoice = invoice;

            rows.add(r);
        }

        log.info("Generated {} in-memory; inserting vehicles...", rows.size());
        insertVehicles(rows);

        log.info("Inserting pricing...");
        insertPricing(rows);

        log.info("Inserting media...");
        insertMedia(rows, rng);

        log.info("Inserting option assignments...");
        insertOptionAssignments(rows, optionIds, rng);

        log.info("Inserting certifications ({})...", certAssigned);
        insertCertifications(rows, rng);

        log.info("Generating embeddings...");
        generateEmbeddings(rows);

        log.info("Resetting identity sequences...");
        jdbc.execute("SELECT setval(pg_get_serial_sequence('vehicles','vehicle_id'), " + VEHICLE_COUNT + ")");

        log.info("VACUUM ANALYZE...");
        jdbc.execute("VACUUM ANALYZE");

        long seconds = (System.currentTimeMillis() - start) / 1000;
        log.info("Seed complete in {}s: {} vehicles ({} USED, {} CERTIFIED_USED)",
                seconds, rows.size(), usedAssigned, certAssigned);
        exit(0);
    }

    // --------- insert helpers ---------

    private void insertVehicles(List<VehicleRow> rows) {
        String sql = """
            INSERT INTO vehicles (
                vehicle_id, vin, vehicle_type, make, model, trim, year, body_style,
                exterior_color, interior_color, drivetrain, transmission, fuel_type, engine,
                mileage, mpg_city, mpg_hwy, doors, seating, cylinders, horsepower,
                condition_grade, title_status, accident_count, previous_owners,
                dealer_id, description, attributes
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, ?::jsonb)
            """;
        batched(rows, sql, (ps, r) -> {
            int i = 1;
            ps.setLong(i++, r.id);
            ps.setString(i++, r.vin);
            ps.setString(i++, r.vehicleType);
            ps.setString(i++, r.make);
            ps.setString(i++, r.model);
            ps.setString(i++, r.trim);
            ps.setShort(i++, r.year);
            ps.setString(i++, r.bodyStyle);
            ps.setString(i++, r.exteriorColor);
            ps.setString(i++, r.interiorColor);
            ps.setString(i++, r.drivetrain);
            ps.setString(i++, r.transmission);
            ps.setString(i++, r.fuelType);
            ps.setString(i++, r.engine);
            ps.setInt(i++, r.mileage);
            ps.setShort(i++, r.mpgCity);
            ps.setShort(i++, r.mpgHwy);
            ps.setShort(i++, r.doors);
            ps.setShort(i++, r.seating);
            ps.setShort(i++, r.cylinders);
            ps.setShort(i++, r.horsepower);
            ps.setString(i++, r.conditionGrade);
            ps.setString(i++, r.titleStatus);
            ps.setShort(i++, r.accidentCount);
            ps.setShort(i++, r.previousOwners);
            ps.setLong(i++, r.dealerId);
            ps.setString(i++, r.description);
            ps.setString(i, r.attributesJson);
        });
    }

    private void insertPricing(List<VehicleRow> rows) {
        String sql = """
            INSERT INTO pricing (vehicle_id, net_price, std_price, msrp, invoice_price,
                                 option_prices, incentives, effective)
            VALUES (?,?,?,?,?, ?::jsonb, ?::jsonb, daterange(CURRENT_DATE, 'infinity', '[)'))
            """;
        batched(rows, sql, (ps, r) -> {
            ps.setLong(1, r.id);
            ps.setBigDecimal(2, r.netPrice);
            ps.setBigDecimal(3, r.stdPrice);
            ps.setBigDecimal(4, r.msrp);
            ps.setBigDecimal(5, r.invoice);
            ps.setString(6, "{}");
            ps.setString(7, "[]");
        });
    }

    private void insertMedia(List<VehicleRow> rows, Random rng) {
        record MediaRow(long vehicleId, String imageType, String url, short seq, String alt) {}
        List<MediaRow> all = new ArrayList<>(rows.size() * 25);
        String[] kinds = {"EXTERIOR","EXTERIOR","EXTERIOR","EXTERIOR","INTERIOR","INTERIOR","INTERIOR","ENGINE","360"};
        for (VehicleRow r : rows) {
            int count = MEDIA_MIN + rng.nextInt(MEDIA_MAX - MEDIA_MIN + 1);
            for (int s = 0; s < count; s++) {
                String kind = kinds[Math.min(s, kinds.length - 1)];
                String url = "https://cdn.example/vehicle/" + r.id + "/" + kind.toLowerCase() + "-" + s + ".jpg";
                String alt = r.year + " " + r.make + " " + r.model + " " + r.trim + " - " + kind.toLowerCase();
                all.add(new MediaRow(r.id, kind, url, (short) s, alt));
            }
        }
        String sql = "INSERT INTO vehicle_media (vehicle_id, image_type, url, sequence_number, alt_text) VALUES (?,?,?,?,?)";
        batched(all, sql, (ps, m) -> {
            ps.setLong(1, m.vehicleId());
            ps.setString(2, m.imageType());
            ps.setString(3, m.url());
            ps.setShort(4, m.seq());
            ps.setString(5, m.alt());
        });
    }

    private void insertOptionAssignments(List<VehicleRow> rows, List<Long> optionIds, Random rng) {
        record Assign(long vehicleId, long optionId) {}
        List<Assign> all = new ArrayList<>(rows.size() * OPTIONS_MAX);
        List<Long> shuffle = new ArrayList<>(optionIds);
        for (VehicleRow r : rows) {
            Collections.shuffle(shuffle, rng);
            int cap = Math.min(optionIds.size(), OPTIONS_MIN + rng.nextInt(OPTIONS_MAX - OPTIONS_MIN + 1));
            for (int i = 0; i < cap; i++) {
                all.add(new Assign(r.id, shuffle.get(i)));
            }
        }
        String sql = "INSERT INTO vehicle_option_assignments (vehicle_id, option_id) VALUES (?,?)";
        batched(all, sql, (ps, a) -> {
            ps.setLong(1, a.vehicleId());
            ps.setLong(2, a.optionId());
        });
    }

    private void insertCertifications(List<VehicleRow> rows, Random rng) {
        List<VehicleRow> certified = rows.stream().filter(r -> "CERTIFIED_USED".equals(r.vehicleType)).toList();
        String sql = """
            INSERT INTO used_vehicle_certifications (
                vehicle_id, vin, program, inspection_points, warranty_miles, warranty_months,
                certification_date, inspection_data, certification_details
            ) VALUES (?,?,?,?,?,?,?, ?::jsonb, ?::jsonb)
            """;
        batched(certified, sql, (ps, r) -> {
            String program = pickProgramFor(r.make);
            ps.setLong(1, r.id);
            ps.setString(2, r.vin);
            ps.setString(3, program);
            ps.setShort(4, (short) (150 + rng.nextInt(25)));
            ps.setInt(5, 24_000 + rng.nextInt(50_000));
            ps.setShort(6, (short) (12 + rng.nextInt(73)));
            ps.setObject(7, LocalDate.now().minusDays(rng.nextInt(400)));
            ps.setString(8, """
                {"brakes":"pass","tires":"pass","fluids":"pass","diagnostics":"pass"}""");
            ps.setString(9, """
                {"transferable":true,"roadsideAssist":true,"loanerProgram":true}""");
        });
    }

    private String pickProgramFor(String make) {
        return switch (make) {
            case "Chevrolet" -> "Chevrolet Certified Pre-Owned";
            case "GMC" -> "GMC Certified Pre-Owned";
            case "Buick" -> "Buick Certified Pre-Owned";
            case "Cadillac" -> "Cadillac Certified Pre-Owned";
            default -> "GM Certified Pre-Owned";
        };
    }

    private void generateEmbeddings(List<VehicleRow> rows) {
        int bs = 64;
        for (int start = 0; start < rows.size(); start += bs) {
            int end = Math.min(start + bs, rows.size());
            List<VehicleRow> slice = rows.subList(start, end);
            List<String> texts = new ArrayList<>(slice.size());
            for (VehicleRow r : slice) texts.add(embedText(r));
            List<float[]> vecs = embeddings.embedBatch(texts);

            String sql = "UPDATE vehicles SET embedding = ?::vector WHERE vehicle_id = ?";
            jdbc.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override public void setValues(PreparedStatement ps, int i) throws SQLException {
                    ps.setString(1, vectorLiteral(vecs.get(i)));
                    ps.setLong(2, slice.get(i).id);
                }
                @Override public int getBatchSize() { return slice.size(); }
            });
            if ((start / bs) % 10 == 0) log.info("  embeddings progress {}/{}", end, rows.size());
        }
    }

    private String embedText(VehicleRow r) {
        return r.year + " " + r.make + " " + r.model + " " + r.trim + " "
                + r.bodyStyle + " " + r.exteriorColor + " " + r.fuelType + " "
                + r.drivetrain + " " + r.transmission + " " + r.engine + " "
                + (r.description == null ? "" : r.description);
    }

    private static String vectorLiteral(float[] v) {
        StringBuilder sb = new StringBuilder(v.length * 8);
        sb.append('[');
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(Float.toString(v[i]));
        }
        sb.append(']');
        return sb.toString();
    }

    // --------- batched dispatcher ---------

    @FunctionalInterface
    interface PsSetter<T> { void set(PreparedStatement ps, T value) throws SQLException; }

    private <T> void batched(List<T> items, String sql, PsSetter<T> setter) {
        for (int start = 0; start < items.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, items.size());
            List<T> slice = items.subList(start, end);
            jdbc.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override public void setValues(PreparedStatement ps, int i) throws SQLException {
                    setter.set(ps, slice.get(i));
                }
                @Override public int getBatchSize() { return slice.size(); }
            });
        }
    }

    // --------- utilities ---------

    private static final char[] VIN_CHARS = "ABCDEFGHJKLMNPRSTUVWXYZ0123456789".toCharArray();

    private String randomVin(Random rng) {
        char[] vin = new char[17];
        for (int i = 0; i < 17; i++) vin[i] = VIN_CHARS[rng.nextInt(VIN_CHARS.length)];
        return new String(vin);
    }

    private String buildDescription(CatalogEntry cat, String trim, int year, String color,
                                    String fuel, String drivetrain, Faker faker) {
        return "This " + year + " " + cat.make() + " " + cat.model() + " " + trim + " in "
                + color + " is a " + fuel.toLowerCase() + " "
                + cat.bodyStyle().toLowerCase() + " with " + drivetrain
                + ". Well-equipped, excellent driver. " + faker.lorem().sentence(12);
    }

    private String buildAttributesJson(int hp, int cyl, String fuel, Faker faker, Random rng) {
        try {
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("stockNumber", "S" + faker.number().digits(8));
            m.put("towCapacityLbs", rng.nextBoolean() ? 6000 + rng.nextInt(7000) : null);
            m.put("payloadLbs", rng.nextBoolean() ? 1200 + rng.nextInt(1400) : null);
            m.put("batteryKwh", "Electric".equals(fuel) ? 65 + rng.nextInt(100) : null);
            m.put("rangeMi", "Electric".equals(fuel) ? 220 + rng.nextInt(200) : null);
            return mapper.writeValueAsString(m);
        } catch (Exception e) {
            return "{}";
        }
    }

    private void exit(int code) {
        Thread t = new Thread(() -> System.exit(code), "seed-exit");
        t.setDaemon(false);
        t.start();
    }

    // --------- row holder ---------

    static class VehicleRow {
        long id;
        String vin;
        String vehicleType;
        String make, model, trim, bodyStyle, exteriorColor, interiorColor, drivetrain, transmission, fuelType, engine;
        short year, mpgCity, mpgHwy, doors, seating, cylinders, horsepower;
        int mileage;
        short accidentCount, previousOwners;
        String conditionGrade, titleStatus, description, attributesJson;
        Long dealerId;
        BigDecimal netPrice, stdPrice, msrp, invoice;
    }
}
