package com.a5thru.a5thrupaymentapp.models.request;

import com.google.gson.annotations.SerializedName;

public class GetNewReadRequest {

    @SerializedName("merchant_id")
    private String merchantID;

    @SerializedName("status")
    private String window;

    public GetNewReadRequest(String merchantID) {
        this.merchantID = merchantID;
        this.window = "Order Window";
    }
}
