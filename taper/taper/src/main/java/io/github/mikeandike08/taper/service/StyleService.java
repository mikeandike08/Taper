package io.github.mikeandike08.taper.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import io.github.mikeandike08.taper.dto.ListResponse;
import io.github.mikeandike08.taper.dto.NewStyle;
import io.github.mikeandike08.taper.dto.StyleInfo;
import io.github.mikeandike08.taper.dto.StyleResponse;
import io.github.mikeandike08.taper.exceptions.InvalidParameterException;
import io.github.mikeandike08.taper.model.Style;
import io.github.mikeandike08.taper.repository.StyleRepository;

@Service
public class StyleService {
    private final StyleRepository styleRepository;

    // The max amount of characters you can put into a /add endpoint
    // max is 1000 characters.
    private final long MAX_CHAR_LENGTH = 1000;

    public StyleService(StyleRepository styleRepository){
        this.styleRepository = styleRepository;
    }

    public ListResponse<StyleInfo> getAllStyles(int page, int size) {
        // Validate the parameters
        if (page < 0)
            throw new InvalidParameterException("Page must be greater than 0");
        if (size <= 0)
            throw new InvalidParameterException("Size must be greater than 0");

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<StyleInfo> result = styleRepository.findAllStyleCounts(pageable); // Only get the name of the style

        // Convert to ListResponse
        ListResponse<StyleInfo> styles = ListResponse.of(result.getContent(), page, size, result.getTotalElements());

        // Return a sublist of the filtered list, with the total
        return styles;
    }

    /**
     * Add styles to the database, if it already exists, throw a 409
     */
    public StyleResponse addStyle(NewStyle style){
        if (style.name().isEmpty()){
            throw new InvalidParameterException("Style must contain a name");
        }
        String name = style.name().trim().toLowerCase(); // Normalize the name

        if (name.isEmpty()){
            throw new InvalidParameterException("Style must have a value");
        }
        if (containsNumber(name)) {
            throw new InvalidParameterException("Style must not contain a number");
        }
        if (name.length() > MAX_CHAR_LENGTH) {
            throw new InvalidParameterException("Style name exceeds the " + MAX_CHAR_LENGTH + " character limit");
        }

        // Should we check if the style is already in styles in backend or frontend?
        // Columns are already locked at the database level (unique = true)
        // But we need to check here as well,
        // so catch DataIntegrity Exceptions in GlobalExceptionHandler, and throw a 409

        // Create a new style
        Style newStyle = new Style(name);

        // Add it to our database
        styleRepository.save(newStyle);

        return new StyleResponse(name);
    }

    /**
     * Checks if a string is a valid number or not.
     * @param str (String)
     * @return Boolean
     */
    private static boolean containsNumber(String str) {
        return str.chars().anyMatch(Character::isDigit);
    }
}
