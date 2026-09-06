package gr.aueb.cf.urbanplanningingreece.mapper;

import gr.aueb.cf.urbanplanningingreece.dto.BuildingInsertDTO;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.urbanplanningingreece.model.Building;
import gr.aueb.cf.urbanplanningingreece.model.StoredFile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Mapper {

    public BuildingReadOnlyDTO mapToBuildingReadOnlyDTO(Building building) {
        if (building == null) return null;

        BuildingReadOnlyDTO dto = new BuildingReadOnlyDTO();
        dto.setId(building.getId());
        dto.setCreatedAt(building.getCreatedAt());
        dto.setUpdatedAt(building.getUpdatedAt());
        dto.setTitle(building.getTitle() != null ? building.getTitle() : "Untitled");
        dto.setDescription(building.getDescription());
        dto.setCityName(building.getCity() != null ? building.getCity().getName() : "Unknown");
        dto.setLocationName(building.getLocation() != null ? building.getLocation().getName() : null);
        dto.setArchitectName(building.getArchitect() != null ? building.getArchitect().getName() : "Unknown");
        dto.setArchitecturalStyleName(building.getArchitecturalStyle() != null
                ? building.getArchitecturalStyle().getName() : "Unknown");
        dto.setCityId(building.getCity() != null ? building.getCity().getId() : null);
        if (building.getLocation() != null && building.getLocation().getLatitude() != null) {
            dto.setLatitude(building.getLocation().getLatitude());
            dto.setLongitude(building.getLocation().getLongitude());
        } else if (building.getCity() != null) {
            dto.setLatitude(building.getCity().getLatitude());
            dto.setLongitude(building.getCity().getLongitude());
        }
        dto.setImageUrl(resolveImageUrl(building));
        dto.setPhotoUrls(resolvePhotoUrls(building));
        dto.setYearBuilt(building.getYearBuilt());
        dto.setUploadedBy(building.getUploadedBy());
        dto.setPhotoCount(building.getPhotoCount() != null ? building.getPhotoCount() : 0);
        dto.setRating(building.getRating() != null ? building.getRating() : java.math.BigDecimal.ZERO);
        dto.setViewCount(building.getViewCount() != null ? building.getViewCount() : 0);

        return dto;
    }

    public Building mapToBuildingEntity(BuildingInsertDTO dto) {
        if (dto == null) return null;

        Building building = new Building();
        building.setTitle(dto.getTitle());
        building.setDescription(dto.getDescription());
        building.setImageUrl(dto.getImageUrl());
        building.setYearBuilt(dto.getYearBuilt());
        building.setUploadedBy(blankToDefault(dto.getUploadedBy(), "Guest"));
        building.setIsActive(true);
        building.setViewCount(0);
        building.setPhotoCount(0);
        building.setRating(java.math.BigDecimal.ZERO);

        return building;
    }

    private List<String> resolvePhotoUrls(Building building) {
        List<String> photoUrls = new ArrayList<>();
        if (building.getPhotos() != null) {
            for (StoredFile photo : building.getPhotos()) {
                if (photo != null && photo.getId() != null) {
                    photoUrls.add("/api/files/" + photo.getId());
                }
            }
        }
        String cover = resolveImageUrl(building);
        if (cover != null && !photoUrls.contains(cover)) {
            photoUrls.add(0, cover);
        }
        return photoUrls;
    }

    private String resolveImageUrl(Building building) {
        if (building.getStoredFile() != null && building.getStoredFile().getId() != null) {
            return "/api/files/" + building.getStoredFile().getId();
        }
        String imageUrl = building.getImageUrl();
        if (imageUrl != null && !imageUrl.isBlank()) {
            return imageUrl.startsWith("/") ? imageUrl : "/" + imageUrl;
        }
        return null;
    }

    private String blankToDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
