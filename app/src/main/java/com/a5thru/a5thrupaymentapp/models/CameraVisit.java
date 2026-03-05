package com.a5thru.a5thrupaymentapp.models;

public class CameraVisit {
    public String cameraId;
    public String image;
    public Customer customer;
    public VisitStatus status;
    public PaymentStatus paymentStatus;
    public Order order;
    public Menu upsell;
    public String region;
    public boolean arrival;
    public int totalVisits;
    public int recurringCustomers;
    public int newCustomers;
}
