package gr.aueb.cf.findbombs.service;

import gr.aueb.cf.findbombs.core.exceptions.EntityInvalidArgumentException;
import gr.aueb.cf.findbombs.core.exceptions.EntityNotFoundException;
import gr.aueb.cf.findbombs.dto.BuildingInsertDTO;
import gr.aueb.cf.findbombs.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.findbombs.model.Building;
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

