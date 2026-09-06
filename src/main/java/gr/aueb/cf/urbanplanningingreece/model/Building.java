package gr.aueb.cf.urbanplanningingreece.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "buildings")
public class Building extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "building_id")
    private Long id;

    @Column(name = "building_name", length = 200)
    private String title;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "architect_id")
    private Architect architect;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "architectural_style_id", nullable = false)
    private ArchitecturalStyle architecturalStyle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stored_file_id")
    private StoredFile storedFile;

    @ManyToMany
    @JoinTable(
            name = "building_photos",
            joinColumns = @JoinColumn(name = "building_id"),
            inverseJoinColumns = @JoinColumn(name = "file_id")
    )
    private List<StoredFile> photos = new ArrayList<>();

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "year_built")
    private Integer yearBuilt;

    @Column(name = "uploaded_by", length = 120)
    private String uploadedBy;

    @Column(name = "photo_count")
    private Integer photoCount = 0;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "5.0")
    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    public void addPhoto(StoredFile file) {
        if (file == null) {
            return;
        }
        if (photos == null) {
            photos = new ArrayList<>();
        }
        photos.add(file);
        if (storedFile == null) {
            storedFile = file;
            imageUrl = "/api/files/" + file.getId();
        }
        photoCount = photos.size();
    }
}
