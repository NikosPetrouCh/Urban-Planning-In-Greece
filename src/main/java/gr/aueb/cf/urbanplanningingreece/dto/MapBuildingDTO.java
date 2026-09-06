package gr.aueb.cf.urbanplanningingreece.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MapBuildingDTO {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private String architecturalStyleName;
    private String architectName;
    private Integer yearBuilt;
    private String uploadedBy;
    private Integer photoCount;
    private String cityName;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
