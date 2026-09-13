package gr.aueb.cf.urbanplanningingreece.config;

import gr.aueb.cf.urbanplanningingreece.model.*;
import gr.aueb.cf.urbanplanningingreece.repository.*;
import gr.aueb.cf.urbanplanningingreece.service.FileStorageService;
import gr.aueb.cf.urbanplanningingreece.util.DummyImageFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
@DependsOn("entityManagerFactory")
public class DataInitializer implements CommandLineRunner {

    private final CityRepository cityRepository;
    private final ArchitecturalStyleRepository styleRepository;
    private final BuildingRepository buildingRepository;
    private final ArchitectRepository architectRepository;
    private final LocationRepository locationRepository;
    private final FileStorageService fileStorageService;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            dropTablesOutsideArchitecturalCatalog();
            relaxLegacyBuildingColumns();

            boolean missingArchitectureData = buildingRepository.count() == 0
                    || styleRepository.count() == 0
                    || architectRepository.count() == 0
                    || buildingRepository.findAll().stream().anyMatch(b -> b.getArchitecturalStyle() == null);

            if (missingArchitectureData) {
                log.info("Seeding architectural catalog and dummy photos...");
                if (buildingRepository.count() > 0) {
                    buildingRepository.deleteAll();
                }
                seedCatalog();
                log.info("Architectural sample data initialized successfully!");
            } else {
                log.info("Architectural catalog already present, skipping seed...");
            }

            attachDatabasePhotosIfMissing();
        } catch (Exception e) {
            log.error("Sample data initialization failed", e);
        }
    }

    private void dropTablesOutsideArchitecturalCatalog() {
        Set<String> architecturalCatalogTables = Set.of(
                "buildings",
                "cities",
                "locations",
                "architects",
                "architectural_styles",
                "stored_files",
                "building_photos"
        );

        try {
            List<String> existingTables = findCurrentSchemaTables();
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
            int removed = 0;
            for (String table : existingTables) {
                if (table == null || !table.matches("[A-Za-z0-9_]+")) {
                    continue;
                }
                if (!architecturalCatalogTables.contains(table.toLowerCase(Locale.ROOT))) {
                    jdbcTemplate.execute("DROP TABLE IF EXISTS `" + table + "`");
                    removed++;
                }
            }
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            if (removed > 0) {
                log.info("Removed {} unused table(s) outside the architectural catalog", removed);
            }
        } catch (Exception e) {
            log.warn("Could not drop unused architectural-catalog tables: {}", e.getMessage());
            try {
                jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            } catch (Exception ignored) {
            }
        }
    }

    private List<String> findCurrentSchemaTables() {
        try {
            return jdbcTemplate.queryForList(
                    "SELECT table_name FROM information_schema.tables WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'",
                    String.class);
        } catch (Exception ignored) {
            return jdbcTemplate.queryForList(
                    "SELECT table_name FROM information_schema.tables WHERE table_schema = 'PUBLIC' AND table_type = 'BASE TABLE'",
                    String.class);
        }
    }

    private void relaxLegacyBuildingColumns() {
        try {
            jdbcTemplate.execute("ALTER TABLE `buildings` MODIFY `building_name` VARCHAR(200) NULL");
        } catch (Exception ignored) {
            // Column may already be nullable or already renamed.
        }
        try {
            jdbcTemplate.execute("ALTER TABLE `buildings` MODIFY `architectural_style_id` BIGINT NULL");
        } catch (Exception ignored) {
        }
        try {
            jdbcTemplate.execute("ALTER TABLE `buildings` MODIFY `architect_id` BIGINT NULL");
        } catch (Exception ignored) {
        }
    }

    private void seedCatalog() {
        City athens = getOrCreateCity("Athens", new BigDecimal("37.9838"), new BigDecimal("23.7275"), 12);
        City thessaloniki = getOrCreateCity("Thessaloniki", new BigDecimal("40.6401"), new BigDecimal("22.9444"), 12);
        City iraklion = getOrCreateCity("Iraklion", new BigDecimal("35.3387"), new BigDecimal("25.1442"), 12);

        ArchitecturalStyle ancient = getOrCreateStyle("Ancient", "Classical and ancient Greek architecture");
        ArchitecturalStyle neoclassical = getOrCreateStyle("Neoclassical", "19th and early 20th century neoclassical architecture");
        ArchitecturalStyle modern = getOrCreateStyle("Modern", "Contemporary buildings from the modern era");
        ArchitecturalStyle futuristic = getOrCreateStyle("Futuristic", "Late 20th and 21st century experimental architecture");

        Architect ictinus = getOrCreateArchitect("Ictinus");
        Architect ziller = getOrCreateArchitect("Ernst Ziller");
        Architect calatrava = getOrCreateArchitect("Santiago Calatrava");
        Architect unknown = getOrCreateArchitect("Unknown");

        Location athensLocation1 = createLocation(athens, "Acropolis Area", "Acropolis Area, Athens",
                new BigDecimal("37.9715"), new BigDecimal("23.7267"));
        Location athensLocation2 = createLocation(athens, "Syntagma Square", "Syntagma Square, Athens",
                new BigDecimal("37.9755"), new BigDecimal("23.7348"));
        Location athensLocation3 = createLocation(athens, "Marousi", "OAKA, Marousi, Athens",
                new BigDecimal("38.0365"), new BigDecimal("23.7876"));
        Location thessalonikiLocation1 = createLocation(thessaloniki, "White Tower", "White Tower, Thessaloniki",
                new BigDecimal("40.6264"), new BigDecimal("22.9484"));
        Location thessalonikiLocation2 = createLocation(thessaloniki, "Aristotelous Square", "Aristotelous Square, Thessaloniki",
                new BigDecimal("40.6323"), new BigDecimal("22.9408"));
        Location thessalonikiLocation3 = createLocation(thessaloniki, "Concert Hall", "Thessaloniki Concert Hall",
                new BigDecimal("40.5982"), new BigDecimal("22.9489"));
        Location iraklionLocation1 = createLocation(iraklion, "Knossos", "Knossos Palace, Iraklion",
                new BigDecimal("35.2978"), new BigDecimal("25.1631"));
        Location iraklionLocation2 = createLocation(iraklion, "Historical Museum", "Historical Museum of Crete, Iraklion",
                new BigDecimal("35.3408"), new BigDecimal("25.1325"));
        Location iraklionLocation3 = createLocation(iraklion, "Port", "Heraklion Port Authority",
                new BigDecimal("35.3428"), new BigDecimal("25.1400"));

        createBuilding("Parthenon", "Iconic ancient Greek temple on the Acropolis",
                athens, athensLocation1, ictinus, ancient, -438, "Maria Papadopoulos", 2);
        createBuilding("National Library of Greece", "Neoclassical building in central Athens",
                athens, athensLocation2, ziller, neoclassical, 1903, "Nikos Georgiou", 1);
        createBuilding("Athens Olympic Sports Complex", "Modern sports facility built for the 2004 Olympics",
                athens, athensLocation3, calatrava, modern, 2004, "Guest Contributor", 1);

        createBuilding("White Tower", "Historic landmark and symbol of Thessaloniki",
                thessaloniki, thessalonikiLocation1, unknown, ancient, 1536, "Maria Papadopoulos", 1);
        createBuilding("Aristotelous Square Buildings", "Neoclassical buildings surrounding the main square",
                thessaloniki, thessalonikiLocation2, ziller, neoclassical, 1918, "Nikos Georgiou", 1);
        createBuilding("Thessaloniki Concert Hall", "Modern cultural center",
                thessaloniki, thessalonikiLocation3, unknown, modern, 2000, "Guest Contributor", 1);

        createBuilding("Knossos Palace", "Ancient Minoan palace complex",
                iraklion, iraklionLocation1, unknown, ancient, -1700, "Maria Papadopoulos", 2);
        createBuilding("Historical Museum of Crete", "Neoclassical museum building",
                iraklion, iraklionLocation2, ziller, neoclassical, 1953, "Nikos Georgiou", 1);
        createBuilding("Heraklion Port Authority", "Modern administrative building",
                iraklion, iraklionLocation3, unknown, modern, 2015, "Guest Contributor", 1);
    }

    private void attachDatabasePhotosIfMissing() {
        for (Building building : buildingRepository.findAll()) {
            if (hasDatabasePhoto(building)) {
                continue;
            }
            attachGeneratedPhoto(building);
        }
    }

    private boolean hasDatabasePhoto(Building building) {
        if (building.getStoredFile() != null && building.getStoredFile().getId() != null) {
            if (building.getImageUrl() == null || !building.getImageUrl().startsWith("/api/files/")) {
                building.setImageUrl("/api/files/" + building.getStoredFile().getId());
                buildingRepository.save(building);
            }
            if (building.getPhotoCount() == null || building.getPhotoCount() == 0) {
                building.setPhotoCount(building.getPhotos() != null ? building.getPhotos().size() : 1);
                buildingRepository.save(building);
            }
            return true;
        }
        return false;
    }

    private void attachGeneratedPhoto(Building building) {
        try {
            String cityName = building.getCity() != null ? building.getCity().getName() : "Greece";
            String styleName = building.getArchitecturalStyle() != null
                    ? building.getArchitecturalStyle().getName() : "Architecture";
            byte[] photo = DummyImageFactory.createBuildingPhoto(building.getTitle(), cityName, styleName);
            StoredFile storedFile = fileStorageService.saveBytes(
                    toFilename(building.getTitle()), "image/png", photo);
            building.addPhoto(storedFile);
            buildingRepository.save(building);
            log.info("Attached database photo for building '{}'", building.getTitle());
        } catch (Exception e) {
            log.error("Could not attach database photo for building '{}'", building.getTitle(), e);
        }
    }

    private City getOrCreateCity(String name, BigDecimal lat, BigDecimal lng, Integer zoom) {
        return cityRepository.findByName(name).orElseGet(() -> createCity(name, lat, lng, zoom));
    }

    private ArchitecturalStyle getOrCreateStyle(String name, String description) {
        return styleRepository.findByName(name).orElseGet(() -> createStyle(name, description));
    }

    private Architect getOrCreateArchitect(String name) {
        return architectRepository.findByName(name).orElseGet(() -> createArchitect(name));
    }

    private City createCity(String name, BigDecimal lat, BigDecimal lng, Integer zoom) {
        City city = new City();
        city.setName(name);
        city.setLatitude(lat);
        city.setLongitude(lng);
        city.setZoomLevel(zoom);
        return cityRepository.save(city);
    }

    private ArchitecturalStyle createStyle(String name, String description) {
        ArchitecturalStyle style = new ArchitecturalStyle();
        style.setName(name);
        style.setDescription(description);
        return styleRepository.save(style);
    }

    private Architect createArchitect(String name) {
        Architect architect = new Architect();
        architect.setName(name);
        return architectRepository.save(architect);
    }

    private Location createLocation(City city, String name, String address, BigDecimal lat, BigDecimal lng) {
        Location location = new Location();
        location.setCity(city);
        location.setName(name);
        location.setStreetAddress(address);
        location.setLatitude(lat);
        location.setLongitude(lng);
        location.setAccessibilityLevel(Location.AccessibilityLevel.PUBLIC);
        return locationRepository.save(location);
    }

    private void createBuilding(String title, String description, City city, Location location,
                                Architect architect, ArchitecturalStyle style, Integer yearBuilt,
                                String uploadedBy, int photoCount) {
        try {
            Building building = new Building();
            building.setTitle(title);
            building.setDescription(description);
            building.setCity(city);
            building.setLocation(location);
            building.setArchitect(architect);
            building.setArchitecturalStyle(style);
            building.setYearBuilt(yearBuilt);
            building.setUploadedBy(uploadedBy);
            building.setIsActive(true);
            building.setRating(new BigDecimal("4.5"));
            building.setViewCount(0);
            building.setPhotoCount(0);
            buildingRepository.save(building);

            int photosToCreate = Math.max(1, photoCount);
            for (int i = 0; i < photosToCreate; i++) {
                String suffix = photosToCreate == 1 ? "" : "-" + (i + 1);
                byte[] photo = DummyImageFactory.createBuildingPhoto(
                        title + suffix, city.getName(), style.getName());
                StoredFile storedFile = fileStorageService.saveBytes(
                        toFilename(title + suffix), "image/png", photo);
                building.addPhoto(storedFile);
            }
            buildingRepository.save(building);
        } catch (Exception e) {
            log.error("Error creating building: {}", title, e);
        }
    }

    private String toFilename(String title) {
        String slug = title == null ? "building" : title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (slug.isBlank()) {
            slug = "building";
        }
        return slug + ".png";
    }
}
