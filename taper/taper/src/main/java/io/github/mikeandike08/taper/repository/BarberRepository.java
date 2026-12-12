package io.github.mikeandike08.taper.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;

import io.github.mikeandike08.taper.model.Barber;

public interface BarberRepository extends JpaRepository<Barber, Long>, JpaSpecificationExecutor<Barber> {
}
