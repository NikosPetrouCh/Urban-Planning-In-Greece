package gr.aueb.cf.urbanplanningingreece.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "architectural_styles")
public class ArchitecturalStyle extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "architectural_style_id")
    private Long id;

    @Column(name = "name", unique = true, nullable = false, length = 80)
    private String name;

    @Lob
    @Column(name = "description")
    private String description;

    @OneToMany(mappedBy = "architecturalStyle", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Building> buildings = new HashSet<>();

    public void addBuilding(Building building) {
        buildings.add(building);
        building.setArchitecturalStyle(this);
    }

    public void removeBuilding(Building building) {
        buildings.remove(building);
        building.setArchitecturalStyle(null);
    }
}
