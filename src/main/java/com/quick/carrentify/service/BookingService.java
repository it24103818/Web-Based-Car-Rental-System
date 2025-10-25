package com.quick.carrentify.service;

import com.quick.carrentify.dto.BookingDTO;

import java.util.List;

public interface BookingService {
    List<BookingDTO> getAllBookings();
    BookingDTO getBookingById(Long id);
    BookingDTO createBooking(BookingDTO bookingDTO);
    BookingDTO updateBooking(BookingDTO bookingDTO);
    void deleteBooking(Long id);
    List<BookingDTO> getBookingsByUserId(Long userId);


    List<BookingDTO> getBookingsByCurrentUser();
    boolean belongsToCurrentUser(Long bookingId);
}