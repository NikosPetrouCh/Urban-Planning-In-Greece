package gr.aueb.cf.urbanplanningingreece.repository;

import gr.aueb.cf.urbanplanningingreece.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByCityId(Long cityId);
}


