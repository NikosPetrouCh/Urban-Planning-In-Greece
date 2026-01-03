package gr.aueb.cf.urbanplanningingreece.repository;

import gr.aueb.cf.urbanplanningingreece.model.BuildingStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BuildingStyleRepository extends JpaRepository<BuildingStyle, Long> {
    
}


