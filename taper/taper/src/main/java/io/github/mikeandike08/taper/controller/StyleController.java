package io.github.mikeandike08.taper.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.mikeandike08.taper.dto.ListResponse;
import io.github.mikeandike08.taper.dto.NewStyle;
import io.github.mikeandike08.taper.dto.StyleInfo;
import io.github.mikeandike08.taper.dto.StyleResponse;
import io.github.mikeandike08.taper.exceptions.ErrorResponse;
import io.github.mikeandike08.taper.service.StyleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping(value="/styles", produces=MediaType.APPLICATION_JSON_VALUE) 
public class StyleController {
    private final StyleService styleService;

    public StyleController(StyleService styleService){
        this.styleService = styleService;
    }
    
    /**
     * Gets a list of all styles
     * @param page @defaultValue = 0
     * @param size @defaultValue = 20
     * @return A PageResult object containing list of styles.
     */
    @Operation (
        summary="Gets a list of all the styles available",
        description = "Returns styles sorted by name ascending."
    )
    @GetMapping
    public ListResponse<StyleInfo> getAllStyles(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return styleService.getAllStyles(page, size);
    }

    // We will want to validate this later on, so nobody that doesnt have access can just add a style.
    @Operation(
        summary="Adds a style to the database"
    )
    @ApiResponse(responseCode = "200", description = "Style added")
    @ApiResponse(
    responseCode = "409",
    description = "Style already exists",
    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
        responseCode= "201",
        description= "Style was created succesfully",
        content = @Content(mediaType="application/json", schema= @Schema(implementation=StyleResponse.class))
    )
    @PostMapping(value="/add", consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StyleResponse> addStyle(@Valid @RequestBody  NewStyle style) {
        StyleResponse savedName = styleService.addStyle(style);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedName);
    }
}
