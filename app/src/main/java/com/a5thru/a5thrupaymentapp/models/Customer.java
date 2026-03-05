package com.a5thru.a5thrupaymentapp.models;

import com.google.gson.JsonObject;

public class Customer {
    public String id;
    public String name;
    public String phone;
    public String typicalOrder;
    public boolean paymentPreApproved;
    public boolean cardExpired;
    public int visitCount;
    public String licensePlate;
}
