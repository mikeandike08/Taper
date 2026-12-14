package io.github.mikeandike08.taper.repository;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import io.github.mikeandike08.taper.model.Barber;

public class BarberSpecification {

    /**
     * Returns any objects to later be used to query for objects with these styles. If there are no styles, will return null, and can use normally.
     * @param styles
     * @return
     */
    public static Specification<Barber> hasStyles(List<String> styles){
        return (root, query, cb) -> {
            if (styles == null || styles.isEmpty()) {
                return null;
            }
            // Normalize the style to make it case-insensitive
            styles.replaceAll(String::toLowerCase);
            query.distinct(true);
            return root.join("styles").get("name").in(styles);
        };
    }
}
