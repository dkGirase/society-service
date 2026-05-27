package com.digitalsociety.society.repository;

import com.digitalsociety.society.entity.Flat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlatRepository extends JpaRepository<Flat, Long> {
    Page<Flat> findAllBySocietyId(Long societyId, Pageable pageable);
    boolean existsBySocietyIdAndBlockNameAndFlatNumber(Long societyId, String blockName, String flatNumber);
    List<Flat> findAllBySocietyId(Long societyId);
    Page<Flat> findAll(Pageable pageable);
}