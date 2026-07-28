package com.homeservices.booking.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.homeservices.booking.entity.Booking;
    
@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
  List<Booking> findByCustomerId(Integer customerId);
  List<Booking> findByProfessionalId(Integer professionalId);
  List<Booking> findByCustomerIdAndStatus(Integer customerId,String status);
  List<Booking> findByProfessionalIdAndStatus(Integer professionalId,String status);

  List<Booking> findByStatusIn(List<String> statuses);

  @Query("SELECT b FROM Booking b WHERE b.status = 'CONFIRMED' AND b.serviceDate < :today")
  List<Booking> findConfirmedPastBookings(@Param("today") LocalDate today);
}