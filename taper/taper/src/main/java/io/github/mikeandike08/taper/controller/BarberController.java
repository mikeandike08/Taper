package io.github.mikeandike08.taper.controller;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.mikeandike08.taper.dto.BarberSummary;
import io.github.mikeandike08.taper.dto.Coordinates;
import io.github.mikeandike08.taper.dto.ListResponse;
import io.github.mikeandike08.taper.exceptions.ResourceNotFoundException;
import io.github.mikeandike08.taper.exceptions.InvalidParameterException;
import io.github.mikeandike08.taper.model.Barber;
import io.github.mikeandike08.taper.model.PageResult;
import io.github.mikeandike08.taper.repository.BarberSpecification;
import io.github.mikeandike08.taper.service.BarberService;
import io.github.mikeandike08.taper.service.GeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


@RestController
@RequestMapping(value="/barbers", produces=MediaType.APPLICATION_JSON_VALUE) 
public class BarberController {
    private final BarberService barberService;
    private final GeoService geoService;

    public BarberController(BarberService barberService, GeoService geoService){
        this.barberService = barberService;
        this.geoService = geoService;
    }

    /**
     * Gets a list of all barbers, can add additional filters by adding styles if needed. (case-insensitive)
     * @param page @defaultValue = 0
     * @param size @defaultValue = 10
     * @param style List<String>. The list of styles you'd like to filter
     * @return A ListResponse object containing a list of barbers, with the key "items"
     */
    @Operation(
        summary="Gets a list of all barbers",
        description = "Returns barbers sorted by id ascending."
    )
    
    @GetMapping
    public ListResponse<BarberSummary> getAllBarbers(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
        @Parameter(description = "Filter by style. Returns barbers with ANY of the given styles. "
        + "Case-insensitive. Repeat the param (?style=fade&style=curly) or use a comma list (?style=fade,curly).") 
        @RequestParam(required = false) List<String> style,
        @Parameter(description = "Filter by coordinates. Must pass in both Latitude and Longitude (?lat=0&lng=21). Cannot be used along with zipcode") 
        @RequestParam(required = false) @ModelAttribute Coordinates coordInfo,
        @Parameter(description="Filter by zipcode. Cannot be used along with coordinates.") 
        @RequestParam(required = false) String zipCode,
        @RequestParam(required = false) String countryCode,
        @RequestParam(required = false) int radius){


        // If we were passed a zipcode, and do NOT have coordinates, convert zipcode -> lat, long

        if (!zipCode.isEmpty() && coordInfo != null) {
            throw new InvalidParameterException("Zip code and Coordinates cannot both be populated.");
        }

        if (!zipCode.isEmpty()){
            // Get our coordinates
            Coordinates coordinate = geoService.getCoordinates(zipCode, countryCode);
        }

        //TODO: Do our search by coordinate

        // Get our list of barbers
        Specification<Barber> spec = Specification.where(BarberSpecification.hasStyles(style));
        PageResult<Barber> barbers = barberService.getBarbers(page, size, spec);

        // Convert to our BarberSummary DTO
        // Takes all Barbers and turn them all into BarberSummary objects,
        // then collect them into a List
        List<BarberSummary> barberSummaries = barbers.items().stream()
            .map(BarberSummary::from)
            .collect(java.util.stream.Collectors.toList());

        // Create a ListResponse, so it has the key "items"
        ListResponse<BarberSummary> response = ListResponse.of(barberSummaries, page, size, barbers.totalItems());
        return response;
    }

    /**
     * Gets a barber by id
     * @param id
     * @return BarberSummary object containing the barber's id, name, shop name, city, state, styles, and profile image URL
     * @throws ResourceNotFoundException if the barber does not exist
     */
    @Operation(
        summary="Gets a barber by id",
        description = "Returns a barber by id. If the barber does not exist, returns a 404 error."
    )
    @GetMapping (value="/{id}")
    public BarberSummary getBarberById(@PathVariable Long id){
        Barber barber = barberService.getBarberById(id);
        return BarberSummary.from(barber);
    }
}
