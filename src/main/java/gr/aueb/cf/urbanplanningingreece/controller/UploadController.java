package gr.aueb.cf.urbanplanningingreece.controller;

import gr.aueb.cf.urbanplanningingreece.core.exceptions.EntityInvalidArgumentException;
import gr.aueb.cf.urbanplanningingreece.dto.BuildingInsertDTO;
import gr.aueb.cf.urbanplanningingreece.model.Artist;
import gr.aueb.cf.urbanplanningingreece.model.BuildingStyle;
import gr.aueb.cf.urbanplanningingreece.model.City;
import gr.aueb.cf.urbanplanningingreece.model.Location;
import gr.aueb.cf.urbanplanningingreece.repository.ArtistRepository;
import gr.aueb.cf.urbanplanningingreece.repository.BuildingStyleRepository;
import gr.aueb.cf.urbanplanningingreece.repository.CityRepository;
import gr.aueb.cf.urbanplanningingreece.repository.LocationRepository;
import gr.aueb.cf.urbanplanningingreece.service.FileStorageService;
import gr.aueb.cf.urbanplanningingreece.service.IBuildingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class UploadController {

    private final IBuildingService buildingService;
    private final FileStorageService fileStorageService;
    private final CityRepository cityRepository;
    private final BuildingStyleRepository styleRepository;
    private final LocationRepository locationRepository;
    private final ArtistRepository artistRepository;

    @GetMapping("/upload")
    public String showUploadForm(Model model) {
        try {
            List<City> cities = cityRepository.findAll();
            List<BuildingStyle> styles = styleRepository.findAll();
            List<Location> locations = locationRepository.findAll();
            List<Artist> artists = artistRepository.findAll();

            model.addAttribute("cities", cities != null ? cities : List.of());
            model.addAttribute("styles", styles != null ? styles : List.of());
            model.addAttribute("locations", locations != null ? locations : List.of());
            model.addAttribute("artists", artists != null ? artists : List.of());
            
            return "upload";
        } catch (Exception e) {
            log.error("Error loading upload form", e);
            model.addAttribute("cities", List.of());
            model.addAttribute("styles", List.of());
            model.addAttribute("locations", List.of());
            model.addAttribute("artists", List.of());
            return "upload";
        }
    }

    @PostMapping("/upload")
    public String handleUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("cityId") Long cityId,
            @RequestParam("styleId") Long styleId,
            @RequestParam(value = "locationId", required = false) Long locationId,
            @RequestParam(value = "artistId", required = false) Long artistId,
            @RequestParam(value = "constructionDate", required = false) String constructionDateStr,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Validate file
            if (file == null || file.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please select an image file");
                return "redirect:/upload";
            }

            // Save file to database and get file ID
            Long fileId = fileStorageService.saveFile(file);

            // Create DTO with file ID as URL
            BuildingInsertDTO dto = new BuildingInsertDTO();
            dto.setTitle(title);
            dto.setDescription(description);
            dto.setCityId(cityId);
            dto.setStyleId(styleId);
            dto.setLocationId(locationId);
            dto.setArtistId(artistId);
            dto.setImageUrl("/api/files/" + fileId);
            
            if (constructionDateStr != null && !constructionDateStr.isEmpty()) {
                try {
                    dto.setConstructionDate(LocalDate.parse(constructionDateStr));
                } catch (Exception e) {
                    log.warn("Invalid date format: {}", constructionDateStr);
                }
            }

            // Save building
            buildingService.saveBuilding(dto);
            
            redirectAttributes.addFlashAttribute("success", "Building uploaded successfully!");
            return "redirect:/gallery";
            
        } catch (EntityInvalidArgumentException e) {
            log.error("Invalid data for upload", e);
            redirectAttributes.addFlashAttribute("error", "Invalid data: " + e.getMessage());
            return "redirect:/upload";
        } catch (IllegalArgumentException e) {
            log.error("File validation error", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/upload";
        } catch (Exception e) {
            log.error("Error uploading building", e);
            redirectAttributes.addFlashAttribute("error", "Error uploading building: " + e.getMessage());
            return "redirect:/upload";
        }
    }
}

