package com.a5thru.a5thrupaymentapp.services;

public class PollerService {

    private static final PollerService ourInstance = new PollerService();

    public static PollerService getInstance() {
        return ourInstance;
    }

    private PollerService() {
    }
}
