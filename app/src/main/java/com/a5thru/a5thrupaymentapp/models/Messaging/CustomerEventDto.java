package com.a5thru.a5thrupaymentapp.models.Messaging;

import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalType;

import java.util.HashMap;

public class CustomerEventDto extends MessageDto {
//    public CustomerInfo customer;
//    public String cameraId;
//    public TerminalType terminalType;
//    public String lprId;
//    public String image;
//    public Boolean arrival;
//    public String locId;
//    public long time;
//    public HashMap queue;

    public String cameraId;
    public String image;
    public CustomerInfo customer;
    public boolean arrival;
    public int totalVisits;
    public int recurringCustomers;
    public int newCustomers;
    public TerminalType terminalType;
    public String lprId;
    public String outletId;
    public long time;
}


