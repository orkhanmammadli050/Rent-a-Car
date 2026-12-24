package com.rentacar.repositories;

import com.rentacar.enums.CarStatus;
import com.rentacar.enums.RentalStatus;
import com.rentacar.enums.Role;
import com.rentacar.models.Car;
import com.rentacar.models.Customer;
import com.rentacar.models.Rental;
import com.rentacar.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.jpa.properties.hibernate.globally_quoted_identifiers=true")
class RentalRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RentalRepository rentalRepository;

    private Car car;
    private Customer customer;

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setBrand("Toyota");
        car.setModel("Corolla");
        car.setYear(2022);
        car.setDailyPrice(BigDecimal.valueOf(50));
        car.setStatus(CarStatus.AVAILABLE);
        entityManager.persist(car);

        User user = new User();
        user.setUsername("testuser");
        user.setPassword("secret");
        user.setRole(Role.USER);
        entityManager.persist(user);

        customer = new Customer();
        customer.setFirstName("Orxan");
        customer.setLastName("Əliyev");
        customer.setEmail("orxan@mail.com");
        customer.setPhoneNumber("+994501234567");
        customer.setDrivingLicenseNumber("AZ12345");
        customer.setUser(user);
        entityManager.persist(customer);

        entityManager.flush();
    }

    private Rental saveRental(LocalDate start, LocalDate end, RentalStatus status, BigDecimal price) {
        Rental rental = new Rental();
        rental.setCar(car);
        rental.setCustomer(customer);
        rental.setStartDate(start);
        rental.setEndDate(end);
        rental.setTotalPrice(price);
        rental.setStatus(status);
        entityManager.persist(rental);
        entityManager.flush();
        return rental;
    }

    @Test
    void findOverlappingRentals_whenDatesOverlap_returnsRental() {
        saveRental(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), RentalStatus.ACTIVE, BigDecimal.valueOf(500));

        List<Rental> result = rentalRepository.findOverlappingRentals(
                car.getId(), LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 15), RentalStatus.ACTIVE);

        assertThat(result).hasSize(1);
    }

    @Test
    void findOverlappingRentals_whenDatesDoNotOverlap_returnsEmpty() {
        saveRental(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), RentalStatus.ACTIVE, BigDecimal.valueOf(500));

        List<Rental> result = rentalRepository.findOverlappingRentals(
                car.getId(), LocalDate.of(2026, 6, 11), LocalDate.of(2026, 6, 20), RentalStatus.ACTIVE);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlappingRentals_whenStatusDiffers_returnsEmpty() {
        saveRental(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 10), RentalStatus.CANCELLED, BigDecimal.valueOf(500));

        List<Rental> result = rentalRepository.findOverlappingRentals(
                car.getId(), LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 8), RentalStatus.ACTIVE);

        assertThat(result).isEmpty();
    }

    @Test
    void getTotalRevenueByStatus_onlyCountsGivenStatus() {
        saveRental(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5), RentalStatus.COMPLETED, BigDecimal.valueOf(200));
        saveRental(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 5), RentalStatus.CANCELLED, BigDecimal.valueOf(999));

        BigDecimal revenue = rentalRepository.getTotalRevenueByStatus(RentalStatus.COMPLETED);

        assertThat(revenue).isEqualByComparingTo(BigDecimal.valueOf(200));
    }

    @Test
    void existsByCarIdAndStatus_whenActiveRentalExists_returnsTrue() {
        saveRental(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), RentalStatus.ACTIVE, BigDecimal.valueOf(300));

        assertThat(rentalRepository.existsByCarIdAndStatus(car.getId(), RentalStatus.ACTIVE)).isTrue();
    }

    @Test
    void existsByCarIdAndStatus_whenNoActiveRental_returnsFalse() {
        saveRental(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5), RentalStatus.COMPLETED, BigDecimal.valueOf(300));

        assertThat(rentalRepository.existsByCarIdAndStatus(car.getId(), RentalStatus.ACTIVE)).isFalse();
    }
}