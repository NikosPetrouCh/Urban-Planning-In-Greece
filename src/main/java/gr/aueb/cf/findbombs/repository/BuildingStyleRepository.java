package gr.aueb.cf.findbombs.repository;

import gr.aueb.cf.findbombs.model.BuildingStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BuildingStyleRepository extends JpaRepository<BuildingStyle, Long> {
    
}


