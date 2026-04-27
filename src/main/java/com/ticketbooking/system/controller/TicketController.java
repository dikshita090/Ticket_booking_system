package com.ticketbooking.system.controller;

import com.ticketbooking.system.dto.ApiResponse;
import com.ticketbooking.system.dto.TicketBookingRequest;
import com.ticketbooking.system.dto.TicketResponse;
import com.ticketbooking.system.service.TicketService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<TicketResponse>> bookTicket(@Valid @RequestBody TicketBookingRequest request) {
        TicketResponse response = ticketService.bookTicket(request);
        return ResponseEntity.ok(ApiResponse.success("Ticket booked successfully", response));
    }

    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> cancelTicket(@PathVariable Long id) {
        TicketResponse response = ticketService.cancelTicket(id);
        return ResponseEntity.ok(ApiResponse.success("Ticket cancelled successfully", response));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TicketResponse>>> getTicketsByUser(@PathVariable Long userId) {
        List<TicketResponse> response = ticketService.getTicketsByUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Tickets fetched successfully", response));
    }
}
