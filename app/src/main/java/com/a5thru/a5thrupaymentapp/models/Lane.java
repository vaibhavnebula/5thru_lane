package com.a5thru.a5thrupaymentapp.models;

import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;

import java.io.Serializable;

public class Lane implements Serializable {
    public String name;
    public String refId;
    public String description;
    public Terminal terminal;
    public Camera camera;
}
