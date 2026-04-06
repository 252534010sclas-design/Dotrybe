package com.example.dotrybe.model;

public class Booking {
    private String bookingId;
    private String serviceName;
    private String userName;
    private String bookingDate;
    private String status;
    private String amount;

    public Booking(String bookingId, String serviceName, String userName, String bookingDate) {
        this.bookingId = bookingId;
        this.serviceName = serviceName;
        this.userName = userName;
        this.bookingDate = bookingDate;
        this.status = "pending";
        this.amount = "$0";
    }

    public Booking(String bookingId, String serviceName, String userName, String bookingDate, String status, String amount) {
        this.bookingId = bookingId;
        this.serviceName = serviceName;
        this.userName = userName;
        this.bookingDate = bookingDate;
        this.status = status;
        this.amount = amount;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }
}
