package com.a5thru.a5thrupaymentapp.services;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import com.a5thru.a5thrupaymentapp.adapters.BooleanTypeAdapter;
import com.a5thru.a5thrupaymentapp.models.CameraVisit;
import com.a5thru.a5thrupaymentapp.models.MessageListener;
import com.a5thru.a5thrupaymentapp.models.Messaging.CustomerEventDto;
import com.a5thru.a5thrupaymentapp.models.Messaging.MessageAction;
import com.a5thru.a5thrupaymentapp.models.Messaging.MessageDto;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalType;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.a5thru.a5thrupaymentapp.utilities.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.microsoft.signalr.HubConnection;
import com.microsoft.signalr.HubConnectionBuilder;
import com.microsoft.signalr.HubConnectionState;
import com.microsoft.signalr.OnClosedCallback;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;

/**
 * Created by ankit on 24/1/19.
 */

public class SocketService {
    private static final String TAG = "SocketService";
    public static final String ACTIVITY_OPTIONS = "activityOptions";

    private static final int NORMAL_CLOSURE_STATUS = 1000;
    private HubConnection hubConnection;
    private static ArrayList<MessageListener> messageListeners = new ArrayList<MessageListener>();
    private String currentLicensePlateRead = "";

    private static final SocketService ourInstance = new SocketService();
//    private static final String wssUrl =  "wss://merchant5thru-dev.herokuapp.com/";
    private static final String wssUrl = Constants.SOCKET_SERVER_URL + "/signalr-hubs/location";

    public String token;
    private Outlet outlet;
    private String cameraId;

    public static SocketService getInstance() {
        return ourInstance;
    }

    private SocketService() {

    }

    private HashMap<String, String> getHeaders() {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + this.token);

        return headers;
    }

    public void connect(Outlet outlet, String token) {

        this.token = token;
        this.outlet = outlet;

        if (!TextUtils.isEmpty(this.token) && (this.outlet != null) && !TextUtils.isEmpty(this.outlet.id)) {
            newConnection();
        }
    }

    public void newConnection() {

        if (hubConnection != null) {
            hubConnection.stop();
            hubConnection.close();
            hubConnection = null;
        }

        hubConnection = HubConnectionBuilder.create(wssUrl + "?locId=" + this.outlet.id)
                    .withAccessTokenProvider(Single.defer(()->{
                        return Single.just(this.token);
                    }))
                .build();

        connect();
    }

    public void connect() {

        try {
            hubConnection.start().subscribe(new CompletableObserver() {
                @Override
                public void onSubscribe(@NonNull Disposable d) {

                }

                @Override
                public void onComplete() {
                    hubConnection.on("CustomerEvent", (response)-> {
                        Gson gson = new Gson();
                        CustomerEventDto msg = gson.fromJson(response, CustomerEventDto.class);

                        msg.action = MessageAction.values()[response.get("action").getAsInt()];
                        msg.terminalType = TerminalType.values()[response.get("terminalType").getAsInt()];

                        if (messageListeners.size() > 0) {
                            for (MessageListener l : messageListeners) {

                                l.onMessageReceived(msg);
                            }
                        }
                    }, JsonObject.class);

                    hubConnection.on("ResponseMessage", (response)-> {

                        Gson gson = new Gson();
                        MessageDto msg = gson.fromJson(response, MessageDto.class);

                        msg.action = MessageAction.values()[response.get("action").getAsInt()];

                        if (messageListeners.size() > 0) {
                            for (MessageListener l : messageListeners) {

                                l.onMessageReceived(msg);
                            }
                        }
                    }, JsonObject.class);
                }

                @Override
                public void onError(@NonNull Throwable e) {
                    reconnectSocketConnection();
                }
            });

            hubConnection.onClosed(e -> reconnectSocketConnection());
        }
        catch (Exception ignored) {
        }


        /*Disposable dispLifecycle = hubConnection.lifecycle()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(lifecycleEvent -> {
                    switch (lifecycleEvent.getType()) {
                        case OPENED:
                            Log.e(TAG, "CONNECTION SUCCESS", lifecycleEvent.getException());
                            break;
                        case ERROR:
                            Log.e(TAG, "Stomp connection error", lifecycleEvent.getException());
                            resetSubscriptions();
                            reconnectSocketConnection();
                            break;
                        case CLOSED:
                            Log.e(TAG, "CONNECTION CLOSED", lifecycleEvent.getException());
                            resetSubscriptions();
                            reconnectSocketConnection();
                            break;
                        case FAILED_SERVER_HEARTBEAT:
                            break;
                    }
                });

        compositeDisposable.add(dispLifecycle);

        // Receive greetings
        Disposable dispTopic = mStompClient.topic("/queue/outlet/" + this.outlet.id + "/camera/" + this.cameraId, headers)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(topicMessage -> {
                    Log.d(TAG, "Received " + topicMessage.getPayload());
//                    addItem(mGson.fromJson(topicMessage.getPayload(), EchoModel.class));
                    GsonBuilder builder = new GsonBuilder();
                    builder.registerTypeAdapter(Boolean.class, new BooleanTypeAdapter());
                    Gson gson = builder.create();

                    CameraVisit message = gson.fromJson(topicMessage.getPayload(), CameraVisit.class);

                    if (messageListeners.size() > 0) {
                        for (MessageListener l : messageListeners) {

                            l.onMessageReceived(message);
//                            l.onTestMessageReceived(message);
                        }
                    }
                }, throwable -> {
                    Log.e(TAG, "Error on subscribe topic", throwable);
                });

        compositeDisposable.add(dispTopic);

        mStompClient.connect(headers);*/
    }

    private void reconnectSocketConnection() {
        if(hubConnection.getConnectionState() == HubConnectionState.DISCONNECTED) {
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    newConnection();
                }
            }, 5000);
        } else {
            Log.i("SignalR", "SSE Reconnected");
        }
    }

    public void disconnect() {
        hubConnection.stop();
    }

    public void addMessageListener(MessageListener listener) {
        if (!messageListeners.contains(listener)) {
            messageListeners.add(listener);
        }
    }

    public void removeMessageListener(MessageListener listener) {
        if (messageListeners.contains(listener)) {
            messageListeners.remove(listener);
        }
    }

    private void resetSubscriptions() {

    }
}
