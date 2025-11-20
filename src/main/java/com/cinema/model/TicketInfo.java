package com.cinema.model;

import java.time.LocalDateTime;

/**
 * DTO class for displaying ticket information in staff panel
 */
public class TicketInfo {
    private int ticketId;
    private int invoiceId;
    private String movieName;
    private String roomName;
    private LocalDateTime showtime;
    private String seatName;
    private double price;
    private String status;
    private LocalDateTime purchaseDate;

    public TicketInfo() {}

    public TicketInfo(int ticketId, int invoiceId, String movieName, String roomName, LocalDateTime showtime, 
                     String seatName, double price, String status, LocalDateTime purchaseDate) {
        this.ticketId = ticketId;
        this.invoiceId = invoiceId;
        this.movieName = movieName;
        this.roomName = roomName;
        this.showtime = showtime;
        this.seatName = seatName;
        this.price = price;
        this.status = status;
        this.purchaseDate = purchaseDate;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public LocalDateTime getShowtime() {
        return showtime;
    }

    public void setShowtime(LocalDateTime showtime) {
        this.showtime = showtime;
    }

    public String getSeatName() {
        return seatName;
    }

    public void setSeatName(String seatName) {
        this.seatName = seatName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
}
