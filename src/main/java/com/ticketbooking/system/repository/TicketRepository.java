package com.ticketbooking.system.repository;

import com.ticketbooking.system.entity.Ticket;
import com.ticketbooking.system.entity.TicketStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUser_IdOrderByTravelDateAsc(Long userId);

    boolean existsByUser_IdAndSourceIgnoreCaseAndDestinationIgnoreCaseAndTravelDateAndStatus(
            Long userId,
            String source,
            String destination,
            LocalDate travelDate,
            TicketStatus status
    );
}
