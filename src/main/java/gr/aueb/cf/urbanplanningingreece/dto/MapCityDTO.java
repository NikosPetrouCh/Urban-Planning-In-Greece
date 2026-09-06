package gr.aueb.cf.urbanplanningingreece.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MapCityDTO {
    private Long id;
    private String name;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer zoomLevel;
    private int buildingCount;
    private List<MapBuildingDTO> buildings = new ArrayList<>();
}
