package gr.aueb.cf.urbanplanningingreece.service;

import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityInvalidArgumentException;
import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityNotFoundException;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingInsertDTO;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.urbanplanningingreece.mapper.Mapper;
import gr.aueb.cf.urbanplanningingreece.model.*;
import gr.aueb.cf.urbanplanningingreece.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BuildingService implements IBuildingService {

    private final BuildingRepository buildingRepository;
    private final CityRepository cityRepository;
    private final LocationRepository locationRepository;
    private final ArchitectRepository architectRepository;
    private final ArchitecturalStyleRepository styleRepository;
    private final FileStorageService fileStorageService;
    private final Mapper mapper;

    @Override
    @Transactional(rollbackOn = Exception.class)
    public Building saveBuilding(BuildingInsertDTO dto) throws EntityInvalidArgumentException {
        try {
            City city = cityRepository.findById(dto.getCityId())
                    .orElseThrow(() -> new EntityInvalidArgumentException("City", "Invalid city id"));

            ArchitecturalStyle style = styleRepository.findById(dto.getArchitecturalStyleId())
                    .orElseThrow(() -> new EntityInvalidArgumentException("ArchitecturalStyle", "Invalid architectural style id"));

            Building building = mapper.mapToBuildingEntity(dto);
            building.setCity(city);
            building.setArchitecturalStyle(style);
            attachStoredFile(building, dto);

            if (dto.getLocationId() != null) {
                Location location = locationRepository.findById(dto.getLocationId())
                        .orElse(null);
                building.setLocation(location);
            }

            if (dto.getArchitectId() != null) {
                Architect architect = architectRepository.findById(dto.getArchitectId())
                        .orElse(null);
                building.setArchitect(architect);
            }

            city.addBuilding(building);
            style.addBuilding(building);

            buildingRepository.save(building);
            log.info("Building with title={} saved.", dto.getTitle());
            return building;

        } catch (EntityInvalidArgumentException e) {
            log.error("Save failed for building with title={}. {}", dto.getTitle(), e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public Page<BuildingReadOnlyDTO> getPaginatedBuildings(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Building> buildingsPage = buildingRepository.findRecentBuildings(pageable);
        return buildingsPage.map(mapper::mapToBuildingReadOnlyDTO);
    }

    @Override
    @Transactional
    public List<BuildingReadOnlyDTO> getBuildingsByCity(Long cityId) {
        List<Building> buildings = buildingRepository.findByCityIdAndIsActiveTrue(cityId);
        return buildings.stream()
                .map(mapper::mapToBuildingReadOnlyDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<BuildingReadOnlyDTO> getRecentBuildings(int limit) {
        try {
            Pageable pageable = PageRequest.of(0, limit);
            Page<Building> buildingsPage = buildingRepository.findTopViewedBuildings(pageable);
            return buildingsPage.getContent().stream()
                    .map(mapper::mapToBuildingReadOnlyDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Error getting recent buildings: {}", e.getMessage());
            return List.of();
        }
    }

    @Override
    @Transactional
    public BuildingReadOnlyDTO getBuildingById(Long id) throws EntityNotFoundException {
        Building building = buildingRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Building", "Building with id " + id + " not found"));

        building.setViewCount(building.getViewCount() + 1);
        buildingRepository.save(building);

        return mapper.mapToBuildingReadOnlyDTO(building);
    }

    @Override
    @Transactional
    public Page<BuildingReadOnlyDTO> searchBuildings(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Building> buildingsPage = buildingRepository.searchByQuery(query, pageable);
        return buildingsPage.map(mapper::mapToBuildingReadOnlyDTO);
    }

    private void attachStoredFile(Building building, BuildingInsertDTO dto) {
        Long fileId = dto.getStoredFileId();
        if (fileId == null) {
            fileId = fileStorageService.getFileIdFromPath(dto.getImageUrl());
        }
        if (fileId == null) {
            return;
        }
        StoredFile storedFile = fileStorageService.getFile(fileId);
        if (storedFile != null) {
            building.addPhoto(storedFile);
        }
    }
}
