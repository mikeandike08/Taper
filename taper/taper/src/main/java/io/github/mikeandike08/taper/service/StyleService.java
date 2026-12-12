package io.github.mikeandike08.taper.service;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import io.github.mikeandike08.taper.exceptions.InvalidParameterException;

import io.github.mikeandike08.taper.model.Style;
import io.github.mikeandike08.taper.repository.StyleRepository;
import io.github.mikeandike08.taper.model.PageResult;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;

@Service
public class StyleService {
    private final StyleRepository styleRepository;

    public StyleService(StyleRepository styleRepository){
        this.styleRepository = styleRepository;
    }

    public PageResult<String> getAllStyles(int page, int size) {
        // Validate the parameters
        if (page < 0)
            throw new InvalidParameterException("Page must be greater than 0");
        if (size <= 0)
            throw new InvalidParameterException("Size must be greater than 0");

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<String> result = styleRepository.findAll(pageable).map(Style::getName); // Only get the name of the style

        // Return a sublist of the filtered list, with the total
        return new PageResult<>(result.getContent(), result.getTotalElements());
    }

    /**
     * Add styles to the database, if it already exists, throw a 409
     */
    public void addStyle(String style){
        String name = style.trim().toLowerCase(); // Normalize the name

        // Check if the name is empty, or contains number
        if (name.isEmpty()){
            throw new InvalidParameterException("style must have a value");
        }
        if (containsNumber(name)) {
            throw new InvalidParameterException("style must not contain a number");
        }

        // Should we check if the style is already in styles in backend or frontend?
        // Columns are already locked at the database level (unique = true)
        // But we need to check here as well,
        // so catch DataIntegrity Exceptions in GlobalExceptionHandler, and throw a 409

        // Create a new style
        Style newStyle = new Style(name);

        // Add it to our database
        styleRepository.save(newStyle);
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
