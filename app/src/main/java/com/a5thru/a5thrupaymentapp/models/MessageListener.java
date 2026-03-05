package com.a5thru.a5thrupaymentapp.models;

import com.a5thru.a5thrupaymentapp.models.Messaging.MessageDto;
import com.google.gson.JsonObject;

public interface MessageListener {
    void onMessageReceived(MessageDto message);
}
