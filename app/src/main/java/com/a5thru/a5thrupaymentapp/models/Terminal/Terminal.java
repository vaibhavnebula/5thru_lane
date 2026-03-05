package com.a5thru.a5thrupaymentapp.models.Terminal;

import com.a5thru.a5thrupaymentapp.models.Camera;

import java.io.Serializable;
import java.util.ArrayList;

public class Terminal implements Serializable {
    public String id;
    public String refId;
    public String name;
    public String description;
    public TerminalType type;
    public TerminalStatus status;
    public Camera camera;
}
