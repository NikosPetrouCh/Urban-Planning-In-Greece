package gr.aueb.cf.urbanplanningingreece.controller;

import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityNotFoundException;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingReadOnlyDTO;
import gr.aueb.cf.urbanplanningingreece.model.City;
import gr.aueb.cf.urbanplanningingreece.repository.CityRepository;
import gr.aueb.cf.urbanplanningingreece.service.IBuildingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final IBuildingService buildingService;
    private final CityRepository cityRepository;

    @GetMapping("/")
    public String home(Model model) {
        try {
            List<BuildingReadOnlyDTO> recentBuildings = buildingService.getRecentBuildings(5);
            model.addAttribute("recentBuildings", recentBuildings != null ? recentBuildings : List.of());
            
            // Safe cities retrieval
            List<City> cities = null;
            try {
                cities = cityRepository.findAll();
            } catch (Exception dbEx) {
                log.warn("Could not fetch cities from database, using empty list", dbEx);
                cities = List.of();
            }
            model.addAttribute("cities", cities != null ? cities : List.of());
            
            return "index";
        } catch (Exception e) {
            log.error("Error loading home page", e);
            model.addAttribute("recentBuildings", List.of());
            model.addAttribute("cities", List.of());
            return "index";
        }
    }

    @GetMapping("/city/{cityId}")
    public String getCityBuildings(@PathVariable Long cityId, Model model) {
        try {
            City city = cityRepository.findById(cityId)
                    .orElseThrow(() -> new EntityNotFoundException("City", "City not found"));
            
            List<BuildingReadOnlyDTO> buildings = buildingService.getBuildingsByCity(cityId);
            model.addAttribute("city", city);
            model.addAttribute("buildings", buildings);
            return "city-gallery";
        } catch (EntityNotFoundException e) {
            log.error("City with id={} was not found.", cityId, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/explore")
    public String explore(Model model) {
        try {
            model.addAttribute("cities", cityRepository.findAll());
        } catch (Exception e) {
            model.addAttribute("cities", List.of());
        }
        return "explore";
    }

    @GetMapping("/building/{id}")
    public String getBuilding(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("building", buildingService.getBuildingById(id));
            return "building";
        } catch (EntityNotFoundException e) {
            log.error("Building with id={} was not found.", id, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "error";
        }
    }

    @GetMapping("/gallery")
    public String getGallery(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<BuildingReadOnlyDTO> buildingsPage = buildingService.getPaginatedBuildings(page, size);
        model.addAttribute("buildingsPage", buildingsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", buildingsPage.getTotalPages());
        return "gallery";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        if (q == null || q.trim().isEmpty()) {
            return "redirect:/gallery";
        }
        Page<BuildingReadOnlyDTO> buildingsPage = buildingService.searchBuildings(q, page, size);
        model.addAttribute("buildingsPage", buildingsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", buildingsPage.getTotalPages());
        model.addAttribute("searchQuery", q);
        return "search-results";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}

