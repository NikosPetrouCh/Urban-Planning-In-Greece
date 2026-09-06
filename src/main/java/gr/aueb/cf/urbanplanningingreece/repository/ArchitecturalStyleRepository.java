package gr.aueb.cf.urbanplanningingreece.repository;

import gr.aueb.cf.urbanplanningingreece.model.ArchitecturalStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArchitecturalStyleRepository extends JpaRepository<ArchitecturalStyle, Long> {
    Optional<ArchitecturalStyle> findByName(String name);
}
