package com.digitalsociety.society.repository;

import com.digitalsociety.society.entity.Flat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlatRepository extends JpaRepository<Flat, Long> {
    Page<Flat> findAllBySocietyId(Long societyId, Pageable pageable);
    boolean existsBySocietyIdAndBlockNameAndFlatNumber(Long societyId, String blockName, String flatNumber);
    List<Flat> findAllBySocietyId(Long societyId);
    Page<Flat> findAll(Pageable pageable);
    // Fetch flat with its parking list size in one query
    @Query("SELECT f FROM Flat f LEFT JOIN FETCH f.parkingList WHERE f.id = :flatId")
    Optional<Flat> findByIdWithParkingList(@Param("flatId") Long flatId);
}