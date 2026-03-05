package com.a5thru.a5thrupaymentapp.models;

import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;

import java.io.Serializable;
import java.util.ArrayList;

public class Outlet implements Serializable {
    public String id;
    public String name;
    public String address;
    public String state;
    public String country;
    public String timezone;
    public Double latitude;
    public Double longitude;
    public String statusNote;
    public String externalId;
    public String brandName;
    public String phone;
    public String email;
    public String city;
    public String zip;
    public String desc;
//    public Operator operator;
//    public ArrayList<Camera> cameras;
//    public ArrayList<Terminal> terminals;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

//    public ArrayList<Camera> getCameras() {
//        return cameras;
//    }
//
//    public void setCameras(ArrayList<Camera> cameras) {
//        this.cameras = cameras;
//    }
}
