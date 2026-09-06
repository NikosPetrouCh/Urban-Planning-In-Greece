package gr.aueb.cf.urbanplanningingreece.controller;

import gr.aueb.cf.urbanplanningingreece.dto.MapCityDTO;
import gr.aueb.cf.urbanplanningingreece.service.MapDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/map")
public class MapApiController {

    private final MapDataService mapDataService;

    @GetMapping(value = "/cities", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<MapCityDTO> getCities() {
        return mapDataService.getCitiesForMap();
    }
}
