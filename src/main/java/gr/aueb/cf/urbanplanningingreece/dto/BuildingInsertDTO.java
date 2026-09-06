package gr.aueb.cf.urbanplanningingreece.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BuildingInsertDTO {

    private String title;

    private String description;

    @NotNull(message = "City is required")
    private Long cityId;

    private Long locationId;

    private Long architectId;

    @NotNull(message = "Architectural style is required")
    private Long architecturalStyleId;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    private Long storedFileId;

    private Integer yearBuilt;

    private String uploadedBy;
}
