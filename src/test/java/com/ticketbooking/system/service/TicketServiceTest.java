package com.ticketbooking.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ticketbooking.system.dto.TicketBookingRequest;
import com.ticketbooking.system.dto.TicketResponse;
import com.ticketbooking.system.entity.Ticket;
import com.ticketbooking.system.entity.TicketStatus;
import com.ticketbooking.system.entity.User;
import com.ticketbooking.system.exception.BookingConflictException;
import com.ticketbooking.system.exception.ResourceNotFoundException;
import com.ticketbooking.system.repository.TicketRepository;
import com.ticketbooking.system.repository.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TicketService ticketService;

    private User user;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Ayush");
        user.setEmail("ayush@example.com");

        ticket = new Ticket();
        ticket.setId(10L);
        ticket.setSource("Delhi");
        ticket.setDestination("Mumbai");
        ticket.setTravelDate(LocalDate.of(2026, 5, 10));
        ticket.setStatus(TicketStatus.BOOKED);
        ticket.setUser(user);
    }

    @Test
    void shouldBookTicketSuccessfully() {
        TicketBookingRequest request = new TicketBookingRequest();
        request.setUserId(1L);
        request.setSource("Delhi");
        request.setDestination("Mumbai");
        request.setTravelDate(LocalDate.of(2026, 5, 10));

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(ticketRepository.existsByUser_IdAndSourceIgnoreCaseAndDestinationIgnoreCaseAndTravelDateAndStatus(
                1L, "Delhi", "Mumbai", LocalDate.of(2026, 5, 10), TicketStatus.BOOKED))
                .thenReturn(false);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        TicketResponse response = ticketService.bookTicket(request);

        assertEquals(10L, response.getId());
        assertEquals("BOOKED", response.getStatus());
    }

    @Test
    void shouldThrowExceptionForDuplicateBooking() {
        TicketBookingRequest request = new TicketBookingRequest();
        request.setUserId(1L);
        request.setSource("Delhi");
        request.setDestination("Mumbai");
        request.setTravelDate(LocalDate.of(2026, 5, 10));

        when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(ticketRepository.existsByUser_IdAndSourceIgnoreCaseAndDestinationIgnoreCaseAndTravelDateAndStatus(
                1L, "Delhi", "Mumbai", LocalDate.of(2026, 5, 10), TicketStatus.BOOKED))
                .thenReturn(true);

        assertThrows(BookingConflictException.class, () -> ticketService.bookTicket(request));
    }

    @Test
    void shouldThrowExceptionWhenCancellingUnknownTicket() {
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.cancelTicket(999L));
    }
}
