package gr.aueb.cf.urbanplanningingreece.config;

import org.springframework.context.annotation.DependsOn;
import gr.aueb.cf.urbanplanningingreece.model.*;
import gr.aueb.cf.urbanplanningingreece.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("dev")
@DependsOn("entityManagerFactory")
public class DataInitializer implements CommandLineRunner {

    private final CityRepository cityRepository;
    private final BuildingStyleRepository styleRepository;
    private final BuildingRepository buildingRepository;
    private final ArtistRepository artistRepository;
    private final LocationRepository locationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (cityRepository.count() > 0) {
            log.info("Data already initialized, skipping...");
            return;
        }

        log.info("Initializing sample data...");

        // Create Cities
        City athens = createCity("Athens", new BigDecimal("37.9838"), new BigDecimal("23.7275"), 12);
        City thessaloniki = createCity("Thessaloniki", new BigDecimal("40.6401"), new BigDecimal("22.9444"), 12);
        City iraklion = createCity("Iraklion", new BigDecimal("35.3387"), new BigDecimal("25.1442"), 12);

        // Create Building Styles
        BuildingStyle ancient = createStyle("Ancient", "Historical buildings from ancient Greece, showcasing classical architecture");
        BuildingStyle neoclassical = createStyle("Neoclassical", "19th and early 20th century neoclassical architecture");
        BuildingStyle modern = createStyle("Modern", "Contemporary buildings from the modern era");
        BuildingStyle futuristic = createStyle("Futuristic", "Modern architectural designs with futuristic elements");

        // Create Artists (Architects/Designers)
        Artist artist1 = createArtist("Classical Architect", "CA1", false);
        Artist artist2 = createArtist("Modern Designer", "MD", false);
        Artist anonymous = createArtist("Unknown", null, true);

        // Create Locations
        Location athensLocation1 = createLocation(athens, "Acropolis Area", "Acropolis Area, Athens", 
            new BigDecimal("37.9850"), new BigDecimal("23.7300"));
        Location athensLocation2 = createLocation(athens, "Syntagma Square", "Syntagma Square, Athens",
            new BigDecimal("37.9815"), new BigDecimal("23.7250"));
        Location thessalonikiLocation1 = createLocation(thessaloniki, "Aristotelous Square", "Aristotelous Square, Thessaloniki",
            new BigDecimal("40.6450"), new BigDecimal("22.9400"));
        Location iraklionLocation1 = createLocation(iraklion, "Knossos Avenue", "Knossos Avenue, Iraklion",
            new BigDecimal("35.3400"), new BigDecimal("25.1450"));

        // Create Buildings for Athens
        createBuilding("Parthenon", "Iconic ancient Greek temple on the Acropolis", 
            athens, athensLocation1, artist1, ancient, "images/Aimages/Aimage1.jpg", LocalDate.now().minusYears(2500));
        createBuilding("National Library of Greece", "Neoclassical building in central Athens", 
            athens, athensLocation2, artist2, neoclassical, "images/Aimages/Aimage2.jpg", LocalDate.now().minusYears(150));
        createBuilding("Athens Olympic Sports Complex", "Modern sports facility built for the 2004 Olympics", 
            athens, athensLocation1, anonymous, modern, "images/Aimages/Aimage3.jpg", LocalDate.now().minusYears(20));

        // Create Buildings for Thessaloniki
        createBuilding("White Tower", "Historic landmark and symbol of Thessaloniki", 
            thessaloniki, thessalonikiLocation1, artist1, ancient, "images/TImages/Timage1.jpg", LocalDate.now().minusYears(600));
        createBuilding("Aristotelous Square Buildings", "Neoclassical buildings surrounding the main square", 
            thessaloniki, thessalonikiLocation1, artist2, neoclassical, "images/TImages/Timage2.jpg", LocalDate.now().minusYears(100));
        createBuilding("Thessaloniki Concert Hall", "Modern cultural center", 
            thessaloniki, thessalonikiLocation1, anonymous, modern, "images/TImages/Timage3.jpg", LocalDate.now().minusYears(25));

        // Create Buildings for Iraklion
        createBuilding("Knossos Palace", "Ancient Minoan palace complex", 
            iraklion, iraklionLocation1, artist1, ancient, "images/IImages/Iimage1.jpg", LocalDate.now().minusYears(3700));
        createBuilding("Historical Museum of Crete", "Neoclassical museum building", 
            iraklion, iraklionLocation1, artist2, neoclassical, "images/IImages/Iimage2.jpg", LocalDate.now().minusYears(80));
        createBuilding("Heraklion Port Authority", "Modern administrative building", 
            iraklion, iraklionLocation1, anonymous, modern, "images/IImages/Iimage3.jpg", LocalDate.now().minusYears(10));

        log.info("Sample data initialized successfully!");
    }

    private City createCity(String name, BigDecimal lat, BigDecimal lng, Integer zoom) {
        City city = new City();
        city.setName(name);
        city.setLatitude(lat);
        city.setLongitude(lng);
        city.setZoomLevel(zoom);
        return cityRepository.save(city);
    }

    private BuildingStyle createStyle(String name, String description) {
        BuildingStyle style = new BuildingStyle();
        style.setName(name);
        style.setDescription(description);
        return styleRepository.save(style);
    }

    private Artist createArtist(String name, String alias, Boolean anonymous) {
        Artist artist = new Artist();
        artist.setName(name);
        artist.setAlias(alias);
        artist.setIsAnonymous(anonymous);
        return artistRepository.save(artist);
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
                                Artist artist, BuildingStyle style, String imageUrl, LocalDate constructionDate) {
        try {
            Building building = new Building();
            building.setTitle(title);
            building.setDescription(description);
            building.setCity(city);
            building.setLocation(location);
            building.setArtist(artist);
            building.setStyle(style);
            building.setImageUrl(imageUrl);
            building.setConstructionDate(constructionDate);
            building.setIsActive(true);
            building.setRating(new BigDecimal("4.5"));
            building.setViewCount(0);
            
            // Save the building first
            buildingRepository.save(building);
            
            // Then update relationships (if needed)
            // The relationships are already set via setters above
        } catch (Exception e) {
            log.error("Error creating building: {}", title, e);
        }
    }
}

