package com.ticketbooking.system.service;

import com.ticketbooking.system.dto.TicketBookingRequest;
import com.ticketbooking.system.dto.TicketResponse;
import com.ticketbooking.system.entity.Ticket;
import com.ticketbooking.system.entity.TicketStatus;
import com.ticketbooking.system.entity.User;
import com.ticketbooking.system.exception.BookingConflictException;
import com.ticketbooking.system.exception.ResourceNotFoundException;
import com.ticketbooking.system.repository.TicketRepository;
import com.ticketbooking.system.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TicketResponse bookTicket(TicketBookingRequest request) {
        logger.info("Booking ticket for user {} from {} to {} on {}",
                request.getUserId(), request.getSource(), request.getDestination(), request.getTravelDate());

        User user = userRepository.findByIdForUpdate(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        boolean duplicateBookingExists =
                ticketRepository.existsByUser_IdAndSourceIgnoreCaseAndDestinationIgnoreCaseAndTravelDateAndStatus(
                        request.getUserId(),
                        request.getSource(),
                        request.getDestination(),
                        request.getTravelDate(),
                        TicketStatus.BOOKED
                );

        if (duplicateBookingExists) {
            throw new BookingConflictException("Duplicate active booking found for the same route and travel date");
        }

        Ticket ticket = new Ticket();
        ticket.setSource(request.getSource());
        ticket.setDestination(request.getDestination());
        ticket.setTravelDate(request.getTravelDate());
        ticket.setStatus(TicketStatus.BOOKED);
        ticket.setUser(user);

        Ticket savedTicket = ticketRepository.save(ticket);
        logger.info("Ticket booked successfully with id {}", savedTicket.getId());
        return mapToResponse(savedTicket);
    }

    @Transactional
    public TicketResponse cancelTicket(Long ticketId) {
        logger.info("Cancelling ticket with id {}", ticketId);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new BookingConflictException("Ticket is already cancelled");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        Ticket updatedTicket = ticketRepository.save(ticket);
        logger.info("Ticket cancelled successfully with id {}", updatedTicket.getId());
        return mapToResponse(updatedTicket);
    }

    public List<TicketResponse> getTicketsByUser(Long userId) {
        logger.info("Fetching tickets for user {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return ticketRepository.findByUser_IdOrderByTravelDateAsc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getSource(),
                ticket.getDestination(),
                ticket.getTravelDate(),
                ticket.getStatus().name(),
                ticket.getUser().getId()
        );
    }
}
