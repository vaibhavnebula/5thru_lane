package com.a5thru.a5thrupaymentapp.models;

import com.google.gson.annotations.SerializedName;

/**
 * Created by ankit on 24/1/19.
 */

public class VehicleInfo {
    private String id;
    private String state;

    @SerializedName("customer_id")
    private String customerID;

    @SerializedName("number_plate")
    private String licenseNumber;

    @SerializedName("vehicle_front_image")
    private String frontImage;

    @SerializedName("vehicle_back_image")
    private String backImage;

    @SerializedName("vehicle_image")
    private String vehicleImage;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCustomerID() {
        return customerID;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getFrontImage() {
        return frontImage;
    }

    public void setFrontImage(String frontImage) {
        this.frontImage = frontImage;
    }

    public String getBackImage() {
        return backImage;
    }

    public void setBackImage(String backImage) {
        this.backImage = backImage;
    }

    public String getVehicleImage() {
        return vehicleImage;
    }

    public void setVehicleImage(String vehicleImage) {
        this.vehicleImage = vehicleImage;
    }
}
