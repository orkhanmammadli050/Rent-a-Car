package com.rentacar.services.impl;

import com.rentacar.dtos.RentalCreateRequest;
import com.rentacar.enums.CarStatus;
import com.rentacar.enums.RentalStatus;
import com.rentacar.exceptions.CarNotAvailableException;
import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Customer;
import com.rentacar.models.Rental;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import com.rentacar.services.RentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    @Override
    public List<Rental> getAllRentals(RentalStatus status) {
        if (status == null) {
            return rentalRepository.findAll();
        }
        return rentalRepository.findByStatus(status);
    }

    @Override
    public List<Rental> getMyRentals(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Bu istifadəçi üçün müştəri profili tapılmadı"));
        return rentalRepository.findByCustomerId(customer.getId());
    }

    @Override
    public Rental getRentalById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("İcarə tapılmadı, id: " + id));
    }

    @Override
    @Transactional
    public Rental createRental(
            Long carId,
            String username,
            RentalCreateRequest request) {

        Car car = carRepository.findById(carId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Avtomobil tapılmadı"));

        Customer customer = customerRepository
                .findByUserUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Müştəri profili tapılmadı"));

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "İcarə tarixləri boş ola bilməz");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Keçmiş tarixə icarə yaratmaq olmaz");
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Bitiş tarixi başlanğıc tarixindən sonra olmalıdır");
        }

        if (car.getStatus() == CarStatus.MAINTENANCE) {
            throw new CarNotAvailableException(
                    "Avtomobil hazırda texniki xidmətdədir");
        }

        List<Rental> overlapping =
                rentalRepository.findOverlappingRentals(
                        carId,
                        startDate,
                        endDate,
                        RentalStatus.ACTIVE
                );

        if (!overlapping.isEmpty()) {
            throw new CarNotAvailableException(
                    "Bu tarixlərdə avtomobil artıq sifariş olunub");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);

        Rental rental = new Rental();
        rental.setCar(car);
        rental.setCustomer(customer);
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        BigDecimal totalPrice = car.getDailyPrice()
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);
        rental.setTotalPrice(totalPrice);
        rental.setStatus(RentalStatus.ACTIVE);

        if (!startDate.isAfter(LocalDate.now())) {
            car.setStatus(CarStatus.RENTED);
            carRepository.save(car);
        }

        return rentalRepository.save(rental);
    }

    @Override
    @Transactional
    public Rental completeRental(Long id) {

        Rental rental = getRentalById(id);

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Yalnız aktiv icarəni tamamlamaq mümkündür");
        }

        rental.setStatus(RentalStatus.COMPLETED);
        Rental savedRental = rentalRepository.save(rental);

        releaseCarIfNoActiveRentals(rental.getCar());

        return savedRental;
    }

    @Override
    @Transactional
    public Rental cancelRental(Long id, String username) {
        Rental rental = getRentalById(id);

        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Müştəri profili tapılmadı"));

        boolean isOwner = rental.getCustomer().getId().equals(customer.getId());
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Bu icarəni ləğv etmək səlahiyyətiniz yoxdur");
        }

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalArgumentException("Yalnız aktiv icarəni ləğv etmək mümkündür");
        }

        if (!rental.getStartDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Başlamış icarəni ləğv etmək olmaz");
        }
        rental.setStatus(RentalStatus.CANCELLED);
        Rental savedRental = rentalRepository.save(rental);

        releaseCarIfNoActiveRentals(rental.getCar());

        return savedRental;
    }


    @Scheduled(fixedRate = 3_600_000)
    @Transactional
    public void markStartedRentals() {
        for (Rental rental : rentalRepository.findByStatus(RentalStatus.ACTIVE)) {
            Car car = rental.getCar();
            if (!rental.getStartDate().isAfter(LocalDate.now())
                    && car.getStatus() == CarStatus.AVAILABLE) {
                car.setStatus(CarStatus.RENTED);
                carRepository.save(car);
            }
        }
    }


    private void releaseCarIfNoActiveRentals(Car car) {
        boolean hasOtherActiveRentals =
                rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqual(
                        car.getId(), RentalStatus.ACTIVE, LocalDate.now());

        if (!hasOtherActiveRentals) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }
    }
}
