package com.a5thru.a5thrupaymentapp.models;

import com.google.gson.annotations.SerializedName;

/**
 * Created by ankit on 24/1/19.
 */

public class PaymentDetails {

    @SerializedName("card_exists")
    private Boolean cardExists;

    @SerializedName("track_data")
    private String trackData;

    @SerializedName("is_default")
    private Boolean isDefault;

    @SerializedName("card_number")
    private String maskedPAN;

    @SerializedName("card_name")
    private String cardholderName;

    @SerializedName("user_id")
    private String userID;

    @SerializedName("expiry_year")
    private String expiryYear;

    @SerializedName("expiry_month")
    private String expiryMonth;

    @SerializedName("cvv")
    private String cvv;

    @SerializedName("ecommerce_capable")
    private Boolean ecommerceCapable;

    private String id;

    public Boolean getCardExists() {
        return cardExists;
    }

    public void setCardExists(Boolean cardExists) {
        this.cardExists = cardExists;
    }

    public String getTrackData() {
        return trackData;
    }

    public void setTrackData(String trackData) {
        this.trackData = trackData;
    }

    public Boolean getDefault() {
        return isDefault;
    }

    public void setDefault(Boolean aDefault) {
        isDefault = aDefault;
    }

    public String getMaskedPAN() {
        return maskedPAN;
    }

    public void setMaskedPAN(String maskedPAN) {
        this.maskedPAN = maskedPAN;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getExpiryYear() {
        return expiryYear;
    }

    public void setExpiryYear(String expiryYear) {
        this.expiryYear = expiryYear;
    }

    public String getExpiryMonth() {
        return expiryMonth;
    }

    public void setExpiryMonth(String expiryMonth) {
        this.expiryMonth = expiryMonth;
    }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    public Boolean getEcommerceCapable() {
        return ecommerceCapable;
    }

    public void setEcommerceCapable(Boolean ecommerceCapable) {
        this.ecommerceCapable = ecommerceCapable;
    }
}
