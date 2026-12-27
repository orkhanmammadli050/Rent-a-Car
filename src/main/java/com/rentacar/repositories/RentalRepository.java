package com.rentacar.repositories;

import com.rentacar.enums.RentalStatus;
import com.rentacar.models.Rental;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    @Query("""
        SELECT r FROM Rental r
        WHERE r.car.id = :carId
        AND r.status = :status
        AND r.startDate <= :endDate
        AND r.endDate >= :startDate
        """)
    List<Rental> findOverlappingRentals(
            @Param("carId") Long carId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") RentalStatus status
    );

    @Query("SELECT COALESCE(SUM(r.totalPrice), 0) FROM Rental r WHERE r.status = :status")
    BigDecimal getTotalRevenueByStatus(@Param("status") RentalStatus status);

    @Query("SELECT r.car, COUNT(r) FROM Rental r GROUP BY r.car ORDER BY COUNT(r) DESC")
    List<Object[]> findMostRentedCars(Pageable pageable);

    List<Rental> findByStatus(RentalStatus status);

    List<Rental> findByCustomerId(Long customerId);

    boolean existsByCarIdAndStatus(Long carId, RentalStatus status);

    boolean existsByCarIdAndStatusAndStartDateLessThanEqual(
            Long carId,
            RentalStatus status,
            LocalDate date
    );

    boolean existsByCarIdAndCustomerIdAndStatus(
            Long carId,
            Long customerId,
            RentalStatus status
    );
}
