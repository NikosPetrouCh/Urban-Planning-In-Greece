package gr.aueb.cf.urbanplanningingreece.service;

import gr.aueb.cf.urbanplanningingreece.dto.MapBuildingDTO;
import gr.aueb.cf.urbanplanningingreece.dto.MapCityDTO;
import gr.aueb.cf.urbanplanningingreece.model.Building;
import gr.aueb.cf.urbanplanningingreece.model.City;
import gr.aueb.cf.urbanplanningingreece.repository.BuildingRepository;
import gr.aueb.cf.urbanplanningingreece.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MapDataService {

    private final CityRepository cityRepository;
    private final BuildingRepository buildingRepository;

    @Transactional(readOnly = true)
    public List<MapCityDTO> getCitiesForMap() {
        Map<Long, MapCityDTO> citiesById = new LinkedHashMap<>();

        cityRepository.findAll().stream()
                .sorted(Comparator.comparing(City::getName, String.CASE_INSENSITIVE_ORDER))
                .forEach(city -> citiesById.put(city.getId(), toCityDto(city)));

        for (Building building : buildingRepository.findActiveWithMapDetails()) {
            City city = building.getCity();
            if (city == null) {
                continue;
            }
            MapCityDTO cityDto = citiesById.computeIfAbsent(city.getId(), ignored -> toCityDto(city));
            cityDto.getBuildings().add(toBuildingDto(building, city));
        }

        citiesById.values().forEach(city -> city.setBuildingCount(city.getBuildings().size()));
        return new ArrayList<>(citiesById.values());
    }

    private MapCityDTO toCityDto(City city) {
        MapCityDTO dto = new MapCityDTO();
        dto.setId(city.getId());
        dto.setName(city.getName());
        dto.setLatitude(city.getLatitude());
        dto.setLongitude(city.getLongitude());
        dto.setZoomLevel(city.getZoomLevel() != null ? city.getZoomLevel() : 12);
        dto.setBuildings(new ArrayList<>());
        return dto;
    }

    private MapBuildingDTO toBuildingDto(Building building, City city) {
        MapBuildingDTO dto = new MapBuildingDTO();
        dto.setId(building.getId());
        dto.setTitle(building.getTitle());
        dto.setDescription(building.getDescription());
        dto.setImageUrl(resolveImageUrl(building));
        dto.setArchitecturalStyleName(building.getArchitecturalStyle() != null
                ? building.getArchitecturalStyle().getName() : null);
        dto.setArchitectName(building.getArchitect() != null ? building.getArchitect().getName() : null);
        dto.setYearBuilt(building.getYearBuilt());
        dto.setUploadedBy(building.getUploadedBy());
        dto.setPhotoCount(building.getPhotoCount());
        dto.setCityName(city.getName());

        BigDecimal latitude = building.getLocation() != null ? building.getLocation().getLatitude() : null;
        BigDecimal longitude = building.getLocation() != null ? building.getLocation().getLongitude() : null;
        dto.setLatitude(latitude != null ? latitude : city.getLatitude());
        dto.setLongitude(longitude != null ? longitude : city.getLongitude());
        return dto;
    }

    private String resolveImageUrl(Building building) {
        if (building.getStoredFile() != null && building.getStoredFile().getId() != null) {
            return "/api/files/" + building.getStoredFile().getId();
        }
        return building.getImageUrl();
    }
}
