package com.homeservices.booking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homeservices.booking.UserInfo;
import com.homeservices.booking.Results.Result;
import com.homeservices.booking.dto.BookingDto;
import com.homeservices.booking.dto.BookingRequest;
import com.homeservices.booking.entity.Booking;
import com.homeservices.booking.service.BookingService;
import com.homeservices.booking.service.UserServiceClient;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    BookingService bookingService;

    @Autowired UserServiceClient userServiceClient;

    @PostMapping
    public ResponseEntity<?> bookService(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles,
            @RequestBody BookingRequest request) {

        if (!roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only customers can make bookings"));
        }

        Result result = bookingService.createBooking(
            userId,
            request.getProfessionalId(),
            request.getServiceCategory(),
            request.getPrice(),
            request.getServiceDate(),
            request.getOfferId()
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingInformation(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles,
            @PathVariable("id") Long id) {

        Booking booking = bookingService.getBookingById(id);
        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new Result(false, "Booking not found"));
        }

        boolean isAdmin = roles.contains("ROLE_ADMIN");
        boolean isCustomer = booking.getCustomerId().equals(userId);
        boolean isProfessional = booking.getProfessionalId().equals(userId);

        if (!isAdmin && !isCustomer && !isProfessional) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "You do not have access to this booking"));
        }

        UserInfo customerInfo = userServiceClient.getUserInfo(booking.getCustomerId());
        UserInfo proInfo = userServiceClient.getUserInfo(booking.getProfessionalId());
        BookingDto bookingDto = BookingDto.fromEntity(booking, customerInfo, proInfo);

        return ResponseEntity.ok(bookingDto);
    }

    @GetMapping("/history")
    public ResponseEntity<?> viewBookingHistory(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only customers can view booking history"));
        }

        List<BookingDto> dtos = BookingDto.fromEntity(bookingService.getCustomerBookings(userId), userServiceClient);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/history/{status}")
    public ResponseEntity<?> viewBookingHistoryByStatus(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles,
            @PathVariable("status") String status) {

        if (!roles.contains("ROLE_CUSTOMER")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only customers can view booking history"));
        }

        List<BookingDto> dtos = BookingDto.fromEntity(bookingService.getCustomerBookings(userId, status), userServiceClient);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/my-services")
    public ResponseEntity<?> viewProviderBookings(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only professionals can view their services"));
        }

        List<BookingDto> dtos = BookingDto.fromEntity(bookingService.getProviderBookings(userId), userServiceClient);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/my-services/{status}")
    public ResponseEntity<?> viewProviderBookingsByStatus(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestHeader("X-User-Roles") String roles,
            @PathVariable("status") String status) {

        if (!roles.contains("ROLE_PROFESSIONAL")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only professionals can view their services"));
        }

        List<BookingDto> dtos = BookingDto.fromEntity(bookingService.getProviderBookings(userId, status), userServiceClient);
        return ResponseEntity.ok(dtos);
    }

    @GetMapping
    public ResponseEntity<?> viewAllBookings(
            @RequestHeader("X-User-Roles") String roles) {

        if (!roles.contains("ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Result(false, "Only admins can view all bookings"));
        }

        List<BookingDto> dtos = BookingDto.fromEntity(bookingService.getAllBookings(), userServiceClient);
        return ResponseEntity.ok(dtos);
    }
}