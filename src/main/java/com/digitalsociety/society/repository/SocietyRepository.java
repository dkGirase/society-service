package com.digitalsociety.society.repository;

import com.digitalsociety.society.entity.Society;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SocietyRepository extends JpaRepository<Society, Long> {
    boolean existsByNameAndCity(String name, String city);
    Page<Society> findAll(Pageable pageable);
    Optional<Society> findById(Long id);
}