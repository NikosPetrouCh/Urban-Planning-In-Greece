package gr.aueb.cf.urbanplanningingreece.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BuildingReadOnlyDTO {
    private Long id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String title;
    private String description;
    private String cityName;
    private String locationName;
    private String architectName;
    private String architecturalStyleName;
    private String imageUrl;
    private List<String> photoUrls = new ArrayList<>();
    private Long cityId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer yearBuilt;
    private String uploadedBy;
    private Integer photoCount;
    private BigDecimal rating;
    private Integer viewCount;
}
