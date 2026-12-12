package io.github.mikeandike08.taper.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import io.github.mikeandike08.taper.model.Style;

import java.util.Collection;
import java.util.List;

public interface StyleRepository extends JpaRepository<Style, Long>{
    List<Style> findByNameIn(Collection<String> names);
}
