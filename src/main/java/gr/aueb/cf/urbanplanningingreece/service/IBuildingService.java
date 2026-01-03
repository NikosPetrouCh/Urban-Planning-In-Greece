package gr.aueb.cf.urbanplanningingreece.service;

import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityInvalidArgumentException;
import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityNotFoundException;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingInsertDTO;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.urbanplanningingreece.model.Building;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IBuildingService {
    
    Building saveBuilding(BuildingInsertDTO dto) throws EntityInvalidArgumentException;
    
    Page<BuildingReadOnlyDTO> getPaginatedBuildings(int page, int size);
    
    List<BuildingReadOnlyDTO> getBuildingsByCity(Long cityId);
    
    List<BuildingReadOnlyDTO> getRecentBuildings(int limit);
    
    BuildingReadOnlyDTO getBuildingById(Long id) throws EntityNotFoundException;
    
    Page<BuildingReadOnlyDTO> searchBuildings(String query, int page, int size);
}

