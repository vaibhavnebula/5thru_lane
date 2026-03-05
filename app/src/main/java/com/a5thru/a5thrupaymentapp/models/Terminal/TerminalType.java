package com.a5thru.a5thrupaymentapp.models.Terminal;

import com.google.gson.annotations.SerializedName;

public enum TerminalType {
    @SerializedName("Order")
    Order,

    @SerializedName("Payment")
    Payment,

    @SerializedName("OrderPayment")
    OrderPayment,

    @SerializedName("Surveillance")
    Surveillance
}
