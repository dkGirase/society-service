package com.digitalsociety.society.repository;

import com.digitalsociety.society.entity.Parking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingRepository extends JpaRepository<Parking, Long> {

    List<Parking> findAllByFlatId(Long flatId);

    @Query("SELECT p FROM Parking p WHERE p.flat.society.id = :societyId")
    Page<Parking> findAllBySocietyId(@Param("societyId") Long societyId, Pageable pageable);

    Page<Parking> findAll(Pageable pageable);

    // ✅ Scoped to society — same parking number allowed in different societies
    @Query("SELECT COUNT(p) > 0 FROM Parking p " +
            "WHERE p.parkingNumber = :parkingNumber " +
            "AND p.flat.society.id = :societyId")
    boolean existsByParkingNumberAndSocietyId(
            @Param("parkingNumber") String parkingNumber,
            @Param("societyId") Long societyId
    );

    // ✅ Scoped to society — exclude current record on update
    @Query("SELECT COUNT(p) > 0 FROM Parking p " +
            "WHERE p.parkingNumber = :parkingNumber " +
            "AND p.flat.society.id = :societyId " +
            "AND p.id != :excludeId")
    boolean existsByParkingNumberAndSocietyIdAndIdNot(
            @Param("parkingNumber") String parkingNumber,
            @Param("societyId") Long societyId,
            @Param("excludeId") Long excludeId
    );

    // ✅ Vehicle number unique globally (a car can't be in two places)
    boolean existsByVehicleNumber(String vehicleNumber);

    // ✅ Vehicle number unique globally — exclude current record on update
    boolean existsByVehicleNumberAndIdNot(String vehicleNumber, Long excludeId);

    @Query("SELECT COUNT(p) > 0 FROM Parking p WHERE p.id = :parkingId AND p.flat.society.id = :societyId")
    boolean existsByIdAndSocietyId(@Param("parkingId") Long parkingId, @Param("societyId") Long societyId);

    @Query("SELECT COUNT(p) > 0 FROM Parking p WHERE p.id = :parkingId AND p.flat.id = :flatId")
    boolean existsByIdAndFlatId(@Param("parkingId") Long parkingId, @Param("flatId") Long flatId);
}