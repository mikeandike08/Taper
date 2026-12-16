package io.github.mikeandike08.taper.repository;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.github.mikeandike08.taper.dto.StyleInfo;
import io.github.mikeandike08.taper.model.Style;

public interface StyleRepository extends JpaRepository<Style, Long>{
    List<Style> findByNameIn(Collection<String> names);

    // See if a name exists
    boolean existsByName(String name);

    // This query finds any styles that has a barber linked to it and returns its count.
    // Allows us to build a list of how many people are using a certain style.
    @Query(
        value = "SELECT new io.github.mikeandike08.taper.dto.StyleInfo(s.name, COUNT(b)) " +
                "FROM Style s LEFT JOIN Barber b ON s MEMBER OF b.styles " +
                "GROUP BY s.id, s.name",
        countQuery = "SELECT COUNT(s) FROM Style s"
    )
    Page<StyleInfo> findAllStyleCounts(Pageable pageable);
}
