package com.a5thru.a5thrupaymentapp.models.response;

/**
 * Created by ankit on 24/1/19.
 */

public class CameraDetail {
    private String cameraGuid;
    private String cameraURL;
    private String window;

    public String getCameraGuid() {
        return cameraGuid;
    }

    public void setCameraGuid(String cameraGuid) {
        this.cameraGuid = cameraGuid;
    }

    public String getCameraURL() {
        return cameraURL;
    }

    public void setCameraURL(String cameraURL) {
        this.cameraURL = cameraURL;
    }

    public String getWindow() {
        return window;
    }

    public void setWindow(String window) {
        this.window = window;
    }
}
