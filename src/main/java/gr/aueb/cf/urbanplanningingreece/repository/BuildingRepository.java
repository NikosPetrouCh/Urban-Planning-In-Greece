package gr.aueb.cf.urbanplanningingreece.repository;

import gr.aueb.cf.urbanplanningingreece.model.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    
    List<Building> findByCityIdAndIsActiveTrue(Long cityId);
    
    List<Building> findByArchitecturalStyleIdAndIsActiveTrue(Long architecturalStyleId);

    List<Building> findByArchitectIdAndIsActiveTrue(Long architectId);
    
    Optional<Building> findByIdAndIsActiveTrue(Long id);

    @Query("SELECT DISTINCT b FROM Building b " +
           "JOIN FETCH b.city " +
           "JOIN FETCH b.architecturalStyle " +
           "LEFT JOIN FETCH b.architect " +
           "LEFT JOIN FETCH b.location " +
           "LEFT JOIN FETCH b.storedFile " +
           "WHERE b.isActive = true")
    List<Building> findActiveWithMapDetails();
    
    @Query("SELECT b FROM Building b WHERE b.isActive = true ORDER BY b.viewCount DESC")
    Page<Building> findTopViewedBuildings(Pageable pageable);
    
    @Query("SELECT b FROM Building b WHERE b.isActive = true ORDER BY b.createdAt DESC")
    Page<Building> findRecentBuildings(Pageable pageable);
    
    @Query("SELECT b FROM Building b " +
           "LEFT JOIN b.architect architect " +
           "LEFT JOIN b.architecturalStyle style " +
           "WHERE b.isActive = true AND (" +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(b.city.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(style.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(architect.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(COALESCE(b.uploadedBy, '')) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Building> searchByQuery(@Param("query") String query, Pageable pageable);
}


