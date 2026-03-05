package com.a5thru.a5thrupaymentapp.models;

import com.google.gson.annotations.SerializedName;

/**
 * Created by ankit on 24/1/19.
 */

public class UserDetail {
    private String id;
    private String name;
    private String avatar;

    @SerializedName("is_active")
    private Boolean isActive;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }
}
