package gr.aueb.cf.urbanplanningingreece.repository;

import gr.aueb.cf.urbanplanningingreece.model.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
    Optional<StoredFile> findByIdAndIsActiveTrue(Long id);
}


