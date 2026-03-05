package com.a5thru.a5thrupaymentapp.models.request;

import com.a5thru.a5thrupaymentapp.BuildConfig;
import com.google.gson.annotations.SerializedName;

/**
 * Created by ankit on 24/1/19.
 */

public class LoginRequest {

    private String username;
    private String password;
    //private String window;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;

//        if (BuildConfig.FLAVOR.equals("payment")) {
//            this.window = "Orders";
//        }
//        else
//            this.window = "Upsell";
    }
}
