package io.github.mikeandike08.taper.service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import io.github.mikeandike08.taper.exceptions.InvalidParameterException;
import io.github.mikeandike08.taper.exceptions.ResourceNotFoundException;
import io.github.mikeandike08.taper.model.Barber;
import io.github.mikeandike08.taper.model.PageResult;
import io.github.mikeandike08.taper.repository.BarberRepository;

import org.springframework.data.jpa.domain.Specification;

@Service
public class BarberService {
    private final BarberRepository barberRepository;

    public BarberService(BarberRepository barberRepository) {
        this.barberRepository = barberRepository;
    }

    /**
     * Returns all barbers, optionally filter by style
     * @ Param page (int) @default value = 0
     * @ Param size (int) @default value = 10
     * @ Param spec (Specification<Barber>) A Predicate for Barber 
     */
    public PageResult<Barber> getBarbers(int page, int size, Specification<Barber> spec){
        // Validate the parameters
        if (page < 0)
            throw new InvalidParameterException("Page must be greater than 0");
        if (size <= 0)
            throw new InvalidParameterException("Size must be greater than 0");
        
        // Filter the list
       
        // Calculate the offset
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));

        // Passing in spec filters by Styles, if there are no styles (styles = null) then it will return all barbers
        // Also filters by ANY not ALL.
        Page<Barber> result = barberRepository.findAll(spec, pageable);

        // Return a sublist of the filtered list, with the total
        return new PageResult<>(result.getContent(), result.getTotalElements());
    }

    public Barber getBarberById(Long id) {
    return barberRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Barber with id " + id + " not found"));
    }
}