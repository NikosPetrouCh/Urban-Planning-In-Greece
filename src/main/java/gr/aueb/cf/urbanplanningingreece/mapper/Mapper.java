package gr.aueb.cf.urbanplanningingreece.mapper;

import gr.aueb.cf.urbanplanningingreece.dto.BuildingInsertDTO;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.urbanplanningingreece.model.Building;
import org.springframework.stereotype.Component;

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
        dto.setArtistName(building.getArtist() != null ? building.getArtist().getName() : "Unknown");
        dto.setStyleName(building.getStyle() != null ? building.getStyle().getName() : "Unknown");
        // If imageUrl already starts with /, use it as is. Otherwise, prepend /
        String imageUrl = building.getImageUrl();
        if (imageUrl != null) {
            if (imageUrl.startsWith("/")) {
                dto.setImageUrl(imageUrl);
            } else {
                dto.setImageUrl("/" + imageUrl);
            }
        } else {
            dto.setImageUrl("/images/sample-photo.jpg");
        }
        dto.setConstructionDate(building.getConstructionDate());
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
        building.setConstructionDate(dto.getConstructionDate());
        building.setIsActive(true);
        building.setViewCount(0);
        building.setRating(java.math.BigDecimal.ZERO);
        
        return building;
    }
}

