package com.ticketbooking.system.dto;

import java.time.LocalDate;

public class TicketResponse {

    private Long id;
    private String source;
    private String destination;
    private LocalDate travelDate;
    private String status;
    private Long userId;

    public TicketResponse() {
    }

    public TicketResponse(Long id, String source, String destination, LocalDate travelDate, String status, Long userId) {
        this.id = id;
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
        this.status = status;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
