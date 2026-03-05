package com.a5thru.a5thrupaymentapp.models;

import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;

import java.io.Serializable;

public class Camera implements Serializable {
    public String assignedId;
    public String id;
    public String rtspUrl;
    public String username;
    public String password;
    public String name;
}
