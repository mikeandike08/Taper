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
}
