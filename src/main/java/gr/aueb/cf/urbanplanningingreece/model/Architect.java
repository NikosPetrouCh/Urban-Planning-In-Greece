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
@Table(name = "architects")
public class Architect extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "architect_id")
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Lob
    @Column(name = "bio")
    private String bio;

    @OneToMany(mappedBy = "architect", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Building> buildings = new HashSet<>();

    public void addBuilding(Building building) {
        buildings.add(building);
        building.setArchitect(this);
    }

    public void removeBuilding(Building building) {
        buildings.remove(building);
        building.setArchitect(null);
    }
}
