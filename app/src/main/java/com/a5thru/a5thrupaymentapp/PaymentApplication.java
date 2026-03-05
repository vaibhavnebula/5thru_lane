package com.a5thru.a5thrupaymentapp;

import android.app.Application;

import com.a5thru.a5thrupaymentapp.utilities.AppManager;

/**
 * Created by ankit on 24/1/19.
 */

public class PaymentApplication extends Application {
    public void onCreate()
    {
        super.onCreate();

        // The first step should always be to initialize the SDK.
        AppManager.initialize(this);
    }
}
