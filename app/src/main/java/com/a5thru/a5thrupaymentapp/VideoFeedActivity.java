package com.a5thru.a5thrupaymentapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
//import android.support.constraint.ConstraintLayout;
//import android.support.v7.app.ActionBar;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.a5thru.a5thrupaymentapp.models.AuthenticationListener;
import com.a5thru.a5thrupaymentapp.models.Camera;
import com.a5thru.a5thrupaymentapp.models.CameraVisit;
import com.a5thru.a5thrupaymentapp.models.Lane;
import com.a5thru.a5thrupaymentapp.models.MessageListener;

import com.a5thru.a5thrupaymentapp.models.Messaging.CustomerEventDto;
import com.a5thru.a5thrupaymentapp.models.Messaging.MessageAction;
import com.a5thru.a5thrupaymentapp.models.Messaging.MessageDto;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalType;
import com.a5thru.a5thrupaymentapp.models.VisitStatus;
import com.a5thru.a5thrupaymentapp.models.response.LoginResponse;
import com.a5thru.a5thrupaymentapp.services.HTTPService;
import com.a5thru.a5thrupaymentapp.services.SocketService;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;

import com.a5thru.a5thrupaymentapp.utilities.Constants;
import com.a5thru.a5thrupaymentapp.utilities.Utilities;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.internal.LinkedTreeMap;
import com.google.gson.reflect.TypeToken;
import com.pedro.vlc.VlcListener;
import com.pedro.vlc.VlcVideoLibrary;

import org.videolan.libvlc.MediaPlayer;
import org.webrtc.DataChannel;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.RendererCommon;
import org.webrtc.SessionDescription;
import org.webrtc.SurfaceViewRenderer;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import fi.vtt.nubomedia.kurentoroomclientandroid.KurentoRoomAPI;
import fi.vtt.nubomedia.kurentoroomclientandroid.RoomError;
import fi.vtt.nubomedia.kurentoroomclientandroid.RoomListener;
import fi.vtt.nubomedia.kurentoroomclientandroid.RoomNotification;
import fi.vtt.nubomedia.kurentoroomclientandroid.RoomResponse;
import fi.vtt.nubomedia.utilitiesandroid.LooperExecutor;
import fi.vtt.nubomedia.webrtcpeerandroid.NBMMediaConfiguration;
import fi.vtt.nubomedia.webrtcpeerandroid.NBMPeerConnection;
import fi.vtt.nubomedia.webrtcpeerandroid.NBMWebRTCPeer;
import tv.danmaku.ijk.media.ijkplayerview.widget.media.IRenderView;
import tv.danmaku.ijk.media.ijkplayerview.widget.media.IjkVideoView;
import tv.danmaku.ijk.media.player.IMediaPlayer;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class VideoFeedActivity extends BaseActivity implements VlcListener, RoomListener, NBMWebRTCPeer.Observer {
    /**
     * Whether or not the system UI should be auto-hidden after
     * {@link #AUTO_HIDE_DELAY_MILLIS} milliseconds.
     */
    private static final boolean AUTO_HIDE = true;

    /**
     * If {@link #AUTO_HIDE} is set, the number of milliseconds to wait after
     * user interaction before hiding the system UI.
     */
    private static final int AUTO_HIDE_DELAY_MILLIS = 3000;

    /**
     * Some older devices needs a small delay between UI widget updates
     * and a change of the status and navigation bar.
     */
    private static final int UI_ANIMATION_DELAY = 300;
    private final Handler mHideHandler = new Handler();
    private View mContentView;
    private final Runnable mHidePart2Runnable = new Runnable() {
        @SuppressLint("InlinedApi")
        @Override
        public void run() {
            // Delayed removal of status and navigation bar

            // Note that some of these constants are new as of API 16 (Jelly Bean)
            // and API 19 (KitKat). It is safe to use them, as they are inlined
            // at compile-time and do nothing on earlier devices.
            mContentView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LOW_PROFILE
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);

            if (isDemoMode) {
                masterView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LOW_PROFILE
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
            }

        }
    };
    private View mControlsView;
    private final Runnable mShowPart2Runnable = new Runnable() {
        @Override
        public void run() {
            // Delayed display of UI elements
            ActionBar actionBar = getSupportActionBar();
            if (actionBar != null) {
                actionBar.show();
            }
            mControlsView.setVisibility(View.VISIBLE);
        }
    };
    private boolean mVisible;
    private final Runnable mHideRunnable = new Runnable() {
        @Override
        public void run() {
            hide();
        }
    };
    /**
     * Touch listener to use for in-layout UI controls to delay hiding the
     * system UI. This is to prevent the jarring behavior of controls going away
     * while interacting with activity UI.
     */
    private final View.OnTouchListener mDelayHideTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            if (AUTO_HIDE) {
                delayedHide(AUTO_HIDE_DELAY_MILLIS);
            }
            return false;
        }
    };

    private VlcVideoLibrary vlcVideoLibrary;

    //region UI Bindings

    @BindView(R.id.loader)
    ProgressBar loader;

    @BindView(R.id.backgroundImageView)
    ImageView backgroundImageView;

    @BindView(R.id.statusTextView)
    TextView statusTextView;

    @BindView(R.id.notificationTextView) TextView notificationTextView;

    @BindView(R.id.readerStatusButton)
    Button readerStatusButton;

    @BindView(R.id.paymentLayout)
    ConstraintLayout paymentLayout;

    @BindView(R.id.upsellsBackgroundImageView)
    ImageView upsellsBackgroundImageView;

    @BindView(R.id.upsellsStatusTextView)
    TextView upsellsStatusTextView;

    @BindView(R.id.upsellsOrderTextView) TextView upsellsOrderTextView;

    @BindView(R.id.upsellsLayout)
    ConstraintLayout upsellsLayout;

    @BindView(R.id.settingsLayout)
    ConstraintLayout settingsLayout;

    @BindView(R.id.secCameraButton)
    Button secCameraButton;

    @BindView(R.id.logoutButton)
    Button logoutButton;

    @BindView(R.id.dismissButton)
    Button dismissButton;

    @BindView(R.id.cameraTextView)
    TextView cameraTextView;

    @BindView(R.id.lprinfoView)
    TextView lprinfoView;

    @BindView(R.id.lprcustomerinfoView)
    TextView lprcustomerinfoView;

    //endregion

    @BindView(R.id.rtsp_player)
    IjkVideoView rtspPlayer;

    Outlet selectedOutlet;
    Lane selectedTerminal;
    Camera selectedCamera;
    Camera paymentCamera;
    ArrayList<Lane> terminals;

    private CustomerEventDto message;
    String paymentWindowCameraID;

    Timer timerObj;

    //Demo mode
    private Boolean isDemoMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isDemoMode)
            setContentView(R.layout.activity_rtc_feed_demo);
        else setContentView(R.layout.activity_rtc_feed_demo);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mVisible = true;
        mControlsView = findViewById(R.id.fullscreen_content_controls);
        mContentView = findViewById(R.id.fullscreen_content);

        hide();

//        mContentView.setWillNotDraw(false);
        // Set up the user interaction to manually show or hide the system UI.
        mContentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                toggle();
            }
        });

        mContentView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                settingsLayout.setVisibility(View.VISIBLE);

                return true;
            }
        });


        initialize();

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                AppManager.removeSharedPreference("SelectedTerminal");

                logout();
//                AppManager.removeSharedPreference("SelectedLane");
//
//                startActivity(new Intent(VideoFeedActivity.this, LoginActivity.class));
            }
        });

        dismissButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                settingsLayout.setVisibility(View.GONE);
            }
        });

        if (!isDemoMode) {
            playCameraFeed();
        }
        else {


            String message = "Camera " + selectedCamera.assignedId + " selected";
            Toast.makeText(VideoFeedActivity.this, message, Toast.LENGTH_SHORT).show();

            cameraTextView.setText("UCAM " + selectedCamera.assignedId);

//            cameraTextView.setText(isSecondaryCameraSelected ? "UCAM 02" : "UCAM 01");

//            Outlet loggedInMerchant = AppManager.getSharedPreference("Outlet", Outlet.class);

            selfUsername = Utilities.generateNewID();//loggedInMerchant.getCameraDetails().get(camera).getCameraGuid();

            this.instantiateKurentoModules();
        }


        initializeSubscribers();


        timerObj = new Timer();
        TimerTask timerTaskObj = new TimerTask() {
            public void run() {
                //perform your action here
                String refreshtoken = AppManager.getSharedPreference("RefreshToken", String.class, "");

                if (!TextUtils.isEmpty(refreshtoken)) {
                    HTTPService.getInstance().refreshToken(refreshtoken, new AuthenticationListener<LoginResponse>() {
                        @Override
                        public void onAuthenticationComplete(LoginResponse response) {
                            SocketService.getInstance().token = response.access_token;
                            AppManager.setSharedPreference("Token", response.access_token);
                            AppManager.setSharedPreference("RefreshToken", response.refresh_token);
                        }

                        @Override
                        public void onAuthenticationFailed(String error) {
                            runOnUiThread(VideoFeedActivity.this::logout);
                        }
                    });
                }
            }
        };
        timerObj.schedule(timerTaskObj, 60000*10, 60000*50);


//        initializeRTSPPlayer();
    }

    private void initialize() {
        selectedOutlet = AppManager.getSharedPreference("SelectedOutlet", Outlet.class);
//        selectedTerminal = AppManager.getSharedPreference("SelectedTerminal", Terminal.class, null);

        selectedTerminal = AppManager.getSharedPreference("SelectedLane", Lane.class, null);


        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Lane>>(){}.getType();
        terminals = gson.fromJson(AppManager.getSharedPreference("Lanes", String.class, ""), type);

        selectedCamera = selectedTerminal.camera;

        for (Lane t : terminals) {
            if (t.terminal.type == TerminalType.Payment) {
                if (t.camera != null)
                    paymentWindowCameraID = t.camera.assignedId;

                break;
            }
        }

        String token = AppManager.getSharedPreference("Token", String.class, "");
//        SocketService.getInstance().connect(selectedOutlet, token);
        SocketService.getInstance().connect(selectedOutlet, token);
    }

    private void initializeRTSPPlayer() {
        rtspPlayer.release(true);

        rtspPlayer.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Loading Camera Feed", Toast.LENGTH_SHORT).show();

        IjkMediaPlayer.loadLibrariesOnce(null);
        IjkMediaPlayer.native_profileBegin(IjkMediaPlayer.IJK_LIB_NAME_FFMPEG);

        rtspPlayer.openZeroVideoDelay(true);
        rtspPlayer.setTimeOut(20*1000*1000);
        rtspPlayer.setAudioHardWare(false);
        rtspPlayer.setH265(true);
        rtspPlayer.setIgnoreRotation(false);
        rtspPlayer.setVideoRotationDegree(0);

        rtspPlayer.setVideoPath("rtsp://"+ selectedCamera.username + ":" + selectedCamera.password + "@" + selectedCamera.rtspUrl.replace("rtsp://", ""), IjkVideoView.IJK_TYPE_HTTP_PLAY);
        rtspPlayer.setOnPreparedListener( new  IMediaPlayer.OnPreparedListener () {
            @Override
            public  void  onPrepared ( IMediaPlayer  mp ) {
                Log.e( TAG , " onPrepared#done! " ) ;
                loader.setVisibility(View.GONE);
            }
        });

        rtspPlayer.setOnErrorListener(new IMediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(IMediaPlayer iMediaPlayer, int i, int i1) {
                Log.e("", "Player error occured");

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        initializeRTSPPlayer();
                    }
                }, 5000);

                return false;
            }
        });

        rtspPlayer.setOnCompletionListener(new IMediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(IMediaPlayer iMediaPlayer) {
                Log.e("", "Player completion received");

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        initializeRTSPPlayer();
                    }
                }, 5000);
            }
        });

        rtspPlayer.setAspectRatio(IRenderView.AR_MATCH_PARENT);
        rtspPlayer.setRender(IjkVideoView.RENDER_SURFACE_VIEW);
    }

    private void initializeVLCLibraryInstance() {
//        mContentView.invalidate();
        mContentView.setVisibility(View.VISIBLE);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);


//        String[] videoOptions = new String[]{":fullscreen"};
        ArrayList<String> vlcOptions = new ArrayList<>();
        vlcOptions.add("--file-caching=150");
        vlcOptions.add("-vvv");
        vlcOptions.add(":fullscreen");
        vlcOptions.add("--drop-late-frames");

        vlcOptions.add("--network-caching=150");
        vlcOptions.add("--live-caching=150");
        vlcOptions.add("--clock-jitter=0");
        vlcOptions.add("--clock-synchro=0");
        vlcOptions.add("--skip-frames");

//        vlcVideoLibrary = new VlcVideoLibrary(this, this, (SurfaceView) mContentView);
        vlcVideoLibrary.setOptions(vlcOptions);
        vlcVideoLibrary.displayMetrics = displayMetrics;
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (!isDemoMode) {
            if ((vlcVideoLibrary != null) && vlcVideoLibrary.isPlaying()) {
                vlcVideoLibrary.vlcListener = null;
                vlcVideoLibrary.stop();
                vlcVideoLibrary = null;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        hide();

        if (!isDemoMode) {
            if (vlcVideoLibrary == null) {
                playCameraFeed();
            }

            initializeRTSPPlayer();
        }

        String refreshtoken = AppManager.getSharedPreference("RefreshToken", String.class, "");

        if (!TextUtils.isEmpty(refreshtoken)) {
            HTTPService.getInstance().refreshToken(refreshtoken, new AuthenticationListener<LoginResponse>() {
                @Override
                public void onAuthenticationComplete(LoginResponse response) {
                    SocketService.getInstance().token = response.access_token;
                    AppManager.setSharedPreference("Token", response.access_token);
                    AppManager.setSharedPreference("RefreshToken", response.refresh_token);

                    HTTPService.getInstance().getMetrics(selectedOutlet.id, new RequestListener<JsonObject>() {
                        @Override
                        public void onRequestComplete(JsonObject response) {

                            runOnUiThread(new Runnable() {

                                @Override
                                public void run() {
                                    try {

                                        if (response.get("today") != null) {
                                            HashMap<String, String> analytics = new HashMap<String, String>() {{
                                                put("totalVisits", "-");
                                                put("newCustomers", "-");
                                                put("recurringVisits", "-");
                                            }};

                                            JsonObject tAnalytics = (JsonObject) response.get("today");


                                            if (tAnalytics != null && tAnalytics.get("totalVisits") != null) {
                                                analytics.put("totalVisits", tAnalytics.get("totalVisits").toString());
                                            }

                                            if (tAnalytics != null && tAnalytics.get("recurringVisits") != null) {
                                                analytics.put("recurringVisits", tAnalytics.get("recurringVisits").toString());
                                            }

                                            if (tAnalytics != null && tAnalytics.get("newCustomers") != null) {
                                                analytics.put("newCustomers", tAnalytics.get("newCustomers").toString());
                                            }

                                            lprinfoView.setVisibility(View.VISIBLE);
                                            lprinfoView.setText("New (" + analytics.get("newCustomers") + ") / Return (" + analytics.get("recurringVisits") + ")" + "  Total Visits: " + analytics.get("totalVisits"));
                                        }
                                    }
                                    catch (Exception ignored) {

                                    }
                                }
                            });

                        }

                        @Override
                        public void onRequestFailed(String reason) {

                        }
                    });
                }

                @Override
                public void onAuthenticationFailed(String error) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            logout();
                        }
                    });
                }
            });
        }
    }

    private void playCameraFeed() {
        /*hide();
        initializeVLCLibraryInstance();

        if (!vlcVideoLibrary.isPlaying()) {
            loader.setVisibility(View.VISIBLE);
            try {
                vlcVideoLibrary.play("rtsp://"+ selectedCamera.username + ":" + selectedCamera.password + "@" + selectedCamera.rtspUrl.replace("rtsp://", ""));
            }
            catch (Exception e) {
                Log.e("VLC", e.toString());
            }
        }*/
    }

    private void toggle() {
        if (mVisible) {
            hide();
        } else {
            show();
        }
    }

    private void hide() {
        // Hide UI first
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
        mControlsView.setVisibility(View.GONE);
        mVisible = false;

        // Schedule a runnable to remove the status and navigation bar after a delay
        mHideHandler.removeCallbacks(mShowPart2Runnable);
        mHideHandler.postDelayed(mHidePart2Runnable, UI_ANIMATION_DELAY);
    }

    @SuppressLint("InlinedApi")
    private void show() {
        // Show the system bar
        mContentView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        if (isDemoMode) {
            masterView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }


        mVisible = true;

        // Schedule a runnable to display UI elements after a delay
        mHideHandler.removeCallbacks(mHidePart2Runnable);
        mHideHandler.postDelayed(mShowPart2Runnable, UI_ANIMATION_DELAY);
    }

    /**
     * Schedules a call to hide() in delay milliseconds, canceling any
     * previously scheduled calls.
     */
    private void delayedHide(int delayMillis) {
        mHideHandler.removeCallbacks(mHideRunnable);
        mHideHandler.postDelayed(mHideRunnable, delayMillis);
    }

    @Override
    public void onComplete() {
        Toast.makeText(this, "Loading Camera Feed", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onError() {
        onStopped();
    }

    @Override
    public void onStopped() {
        Toast.makeText(this, "Unable to play Camera Feed. Retrying in 10 seconds...", Toast.LENGTH_SHORT).show();
        vlcVideoLibrary.vlcListener = null;
        vlcVideoLibrary.stop();
        vlcVideoLibrary = null;
        mContentView.setVisibility(View.GONE);

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                playCameraFeed();
            }
        }, 10000);
    }

    @Override
    public void onBuffering(MediaPlayer.Event event) {
        Log.i("EVENT", "buffering ---- " + Float.toString(event.getBuffering()));

        if (event.getBuffering() > 98) {
            loader.setVisibility(View.GONE);
        }
    }

    private void initializeSubscribers() {
        SocketService.getInstance().addMessageListener(messageListener);
    }

    private void displayUpsellView() {
        upsellsLayout.setVisibility(View.VISIBLE);

        /*if (message.image != null) {
            try {
                byte[] decodedString = Base64.decode(message.image, Base64.DEFAULT);
                Bitmap decodedImage = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

                upsellsBackgroundImageView.setImageBitmap(decodedImage);
            }
            catch (Exception e) {


            }
        }

        if ((message.customer.typicalOrder != null) && !TextUtils.isEmpty(message.customer.typicalOrder)) {

            if ((message.customer.name != null) && !TextUtils.isEmpty(message.customer.name)) {
                upsellsStatusTextView.setText("Welcome back "  + message.customer.name + "! Will that be your usual " + message.customer.typicalOrder + " today?");
            }
            else {
                upsellsStatusTextView.setText("Welcome back! Will that be your usual " + message.customer.typicalOrder + " today?");
            }

        }
        else {
//            upsellsStatusTextView.setText("Welcome to KFC! How can I serve you?");
//            upsellsStatusTextView.setText("New Customer");
            upsellsStatusTextView.setText("Welcome to " + selectedOutlet.brandName + "! How can I serve you?");
        }

        upsellsStatusTextView.setTextColor(Color.parseColor("#ffffff"));*/
    }

    private void dismissUpsellView() {
        upsellsOrderTextView.setVisibility(View.INVISIBLE);
        upsellsLayout.setVisibility(View.GONE);
    }


    private final MessageListener messageListener = new MessageListener() {
        @Override
        public void onMessageReceived(final MessageDto message) {

            if (message == null)
                return;

            // LPR Test code added for Wendy's demo

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (message.action == MessageAction.LPR) {
                        CustomerEventDto customerEventMessage = (CustomerEventDto) message;

                        if (customerEventMessage.terminalType != TerminalType.Order)
                            return;

                        boolean arrival = customerEventMessage.arrival;

                        if (arrival) {
                            lprcustomerinfoView.setVisibility(View.VISIBLE);
                            lprcustomerinfoView.setText(customerEventMessage.customer.visitCount > 1? "Return Customer": "New Customer");
                        }
                        else {
                            if ((VideoFeedActivity.this.message != null) && VideoFeedActivity.this.message.lprId.equalsIgnoreCase(((CustomerEventDto) message).lprId)) {
                                lprcustomerinfoView.setVisibility(View.GONE);
//                        lprcustomerinfoView.setText("");
                            }

                            return;
                        }

                        VideoFeedActivity.this.message = customerEventMessage;


                    }
                    else if (message.action == MessageAction.Analytics) {
                        try {

                            if (message.message.get("today") != null) {
                                HashMap<String, String> analytics = new HashMap<String, String>() {{
                                    put("totalVisits", "-");
                                    put("newCustomers", "-");
                                    put("recurringVisits", "-");
                                }};

                                LinkedTreeMap tAnalytics = (LinkedTreeMap) message.message.get("today");


                                if (tAnalytics != null && tAnalytics.get("totalVisits") != null) {
                                    analytics.put("totalVisits", String.valueOf(((Double)tAnalytics.get("totalVisits")).intValue()));
                                }

                                if (tAnalytics != null && tAnalytics.get("recurringVisits") != null) {
                                    analytics.put("recurringVisits", String.valueOf(((Double)tAnalytics.get("recurringVisits")).intValue()));
                                }

                                if (tAnalytics != null && tAnalytics.get("newCustomers") != null) {
                                    analytics.put("newCustomers", String.valueOf(((Double)tAnalytics.get("newCustomers")).intValue()));
                                }

                                lprinfoView.setText("New (" + analytics.get("newCustomers") + ") / Return (" + analytics.get("recurringVisits") + ")" + "  Total Visits: " + analytics.get("totalVisits"));
                            }
                        }
                        catch (Exception ignored) {

                        }
                    }
                }
            });

            /*if ((VideoFeedActivity.this.message != null) && (VideoFeedActivity.this.message.status == message.status) && message.customer.id.equalsIgnoreCase(VideoFeedActivity.this.message.customer.id)) {

                if (message.cameraId.equalsIgnoreCase(paymentWindowCameraID)) {
                    VideoFeedActivity.this.message = null;
                    dismissUpsellView();
                }

                return;
            }

            if ((VideoFeedActivity.this.message != null) && message.customer.id.equalsIgnoreCase(VideoFeedActivity.this.message.customer.id)) {

                if (message.cameraId.equalsIgnoreCase(paymentWindowCameraID)) {
                    VideoFeedActivity.this.message = null;
                    dismissUpsellView();

                    return;
                }

            }

            if (message.cameraId.equalsIgnoreCase(paymentWindowCameraID)) {
                return;
            }


            if (!message.cameraId.equalsIgnoreCase(selectedCamera.assignedId)) {
                return;
            }

            VideoFeedActivity.this.message = message;

            if (message.status != VisitStatus.CUSTOMER_ARRIVED) {
                if (message.upsell != null) {
                    upsellsOrderTextView.setVisibility(View.VISIBLE);
//                    upsellsOrderTextView.setText("Your order is a " + message.order.menuOrders.get(0).menu.item + ". Would you like to add " + message.upsell.item +" to that?");

                    upsellsOrderTextView.setText("Would you like to add " + message.upsell.item +" to your order for just $" + message.upsell.price + "?");

//                    upsellsOrderTextView.setText("Would you like to try our new " + message.order.menuOrders.get(0).menu.item + " today?");
                    upsellsOrderTextView.setTextColor(Color.parseColor("#ff8333"));
                }
            }
            else {
                dismissUpsellView();

                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        displayUpsellView();
                    }
                }, 1000);
            }*/
        }
    };

    private void unsubscribeAndFinish(boolean delay) {
        if (delay) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    paymentLayout.setVisibility(View.GONE);
                }
            }, 4000);
        }
        else {
            paymentLayout.setVisibility(View.GONE);
        }
    }


    //region WebRTC for Demo

    private static KurentoRoomAPI kurentoRoomAPI;
    private LooperExecutor executor;
    private String wsUri = Constants.SERVER_URL;
    private int indexNumber = 0;
    public static Map<String, Boolean> userPublishList = new HashMap<>();

    private NBMWebRTCPeer nbmWebRTCPeer;

    @BindView(R.id.gl_surface)
    public SurfaceViewRenderer masterView;

    @BindView(R.id.gl_surface_local)
    public SurfaceViewRenderer localView;

    private Map<Integer, String> videoRequestUserMapping;
    private int publishVideoRequestId;

    private Handler mHandler = null;
    private CallState callState;

    private enum CallState{
        IDLE, PUBLISHING, PUBLISHED, WAITING_REMOTE_USER, RECEIVING_REMOTE_USER
    }

    private String selfUsername;

    @Override
    public void onStart() {
        super.onStart();

        if (isDemoMode) {
            masterView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {



                    settingsLayout.setVisibility(View.VISIBLE);

                    return true;
                }
            });

            if (!kurentoRoomAPI.isWebSocketConnected()) {
                Log.i(TAG, "Connecting to room at " + wsUri);
                kurentoRoomAPI.connectWebSocket();
            }
        }
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "onDestroy");

        if (isDemoMode) {
            if (kurentoRoomAPI.isWebSocketConnected()) {
                kurentoRoomAPI.sendLeaveRoom(indexNumber);
                kurentoRoomAPI.disconnectWebSocket();
            }
            executor.requestStop();
        }

        super.onDestroy();
    }

    private void instantiateKurentoModules() {
        executor = new LooperExecutor();
        executor.requestStart();

        kurentoRoomAPI = new KurentoRoomAPI(executor, wsUri, this);

        // Load test certificate from assets
        CertificateFactory cf;
        try {
            cf = CertificateFactory.getInstance("X.509");
            InputStream caInput = new BufferedInputStream(this.getAssets().open("kurento_room_base64.cer"));
            Certificate ca = cf.generateCertificate(caInput);
            kurentoRoomAPI.addTrustedCertificate("ca", ca);
        } catch (CertificateException | IOException e) {
            e.printStackTrace();
        }

        kurentoRoomAPI.useSelfSignedCertificate(true);
    }

    private void joinRoom () {
        Constants.id++;
        indexNumber = Constants.id;
        Log.i(TAG, "Joinroom: User: " + selfUsername + ", Room: " + Constants.ROOM_NAME_UPSELLS + " id:" + indexNumber);
        if (kurentoRoomAPI.isWebSocketConnected()) {
            kurentoRoomAPI.sendJoinRoom(selfUsername, Constants.ROOM_NAME_UPSELLS, true, indexNumber);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    startCall();
                }
            }, 5000);


        }
    }

    private void startCall() {
        mHandler = new Handler();
        callState = CallState.IDLE;

        EglBase rootEglBase = EglBase.create();
        masterView.init(rootEglBase.getEglBaseContext(), null);
        masterView.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL);
        localView.init(rootEglBase.getEglBaseContext(), null);
        localView.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL);

        NBMMediaConfiguration peerConnectionParameters = new NBMMediaConfiguration(
                NBMMediaConfiguration.NBMRendererType.OPENGLES,
                NBMMediaConfiguration.NBMAudioCodec.OPUS, 0,
                NBMMediaConfiguration.NBMVideoCodec.VP8, 0,
                new NBMMediaConfiguration.NBMVideoFormat(352, 288, PixelFormat.RGB_888, 20),
                NBMMediaConfiguration.NBMCameraPosition.FRONT);

        videoRequestUserMapping = new HashMap<>();

        nbmWebRTCPeer = new NBMWebRTCPeer(peerConnectionParameters, this, localView, this);
        nbmWebRTCPeer.registerMasterRenderer(masterView);
        Log.i(TAG, "Initializing nbmWebRTCPeer...");
        nbmWebRTCPeer.initialize();
        callState = CallState.PUBLISHING;
//        mCallStatus.setText("Publishing...");

//        nbmWebRTCPeer.startLocalMedia();
    }

    private Runnable offerWhenReady = new Runnable() {
        @Override
        public void run() {
            // Generate offers to receive video from all peers in the room
            for (Map.Entry<String, Boolean> entry : userPublishList.entrySet()) {
                if (entry.getValue()) {
                    GenerateOfferForRemote(entry.getKey());
                    Log.i(TAG, "I'm " + selfUsername + " DERP: Generating offer for peer " + entry.getKey());
                    // Set value to false so that if this function is called again we won't
                    // generate another offer for this user
                    entry.setValue(false);
                }
            }
        }
    };

    private void GenerateOfferForRemote(String remote_name){
        nbmWebRTCPeer.generateOffer(remote_name, false);
        callState = CallState.WAITING_REMOTE_USER;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
//                mCallStatus.setText(R.string.waiting_remote_stream);
            }
        });
    }

    @Override
    public void onRoomResponse(RoomResponse response) {
        if (response.getMethod()==KurentoRoomAPI.Method.JOIN_ROOM) {
            userPublishList = new HashMap<>(response.getUsers());
        }

        Log.d(TAG, "OnRoomResponse:" + response);
        int requestId =response.getId();

        if (requestId == publishVideoRequestId){

            Log.e(TAG, "INSIDE REQID = PUBLISHREQID");

            SessionDescription sd = new SessionDescription(SessionDescription.Type.ANSWER,
                    response.getValue("sdpAnswer").get(0));

            // Check if we are waiting for publication of our own vide
            if (callState == CallState.PUBLISHING){
                callState = CallState.PUBLISHED;
                nbmWebRTCPeer.processAnswer(sd, "local");
                mHandler.postDelayed(offerWhenReady, 2000);

                Log.e(TAG, "INSIDE PUBLISHING");
                // Check if we are waiting for the video publication of the other peer
            } else if (callState == CallState.WAITING_REMOTE_USER){
                //String user_name = Integer.toString(publishVideoRequestId);
                callState = CallState.RECEIVING_REMOTE_USER;
                String connectionId = videoRequestUserMapping.get(publishVideoRequestId);
                nbmWebRTCPeer.processAnswer(sd, connectionId);
                Log.e(TAG, "INSIDE WAITING_REMOTE_USER");
            }
        }
    }

    @Override
    public void onRoomError(RoomError error) {
        Log.wtf(TAG, error.toString());
        if(error.getCode() == 104) {
            Toast.makeText(this, "Username already taken", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRoomNotification(RoomNotification notification) {
        Map<String, Object> map = notification.getParams();

        // Somebody left the room
        if(notification.getMethod().equals(RoomListener.METHOD_PARTICIPANT_LEFT)) {
            final String user = map.get("name").toString();

        }

        // Somebody joined the room
        else if(notification.getMethod().equals(RoomListener.METHOD_PARTICIPANT_JOINED)) {
            final String user = map.get("id").toString();

        }

        else if(notification.getMethod().equals(RoomListener.METHOD_ICE_CANDIDATE)) {
            String sdpMid = map.get("sdpMid").toString();
            int sdpMLineIndex = Integer.valueOf(map.get("sdpMLineIndex").toString());
            String sdp = map.get("candidate").toString();
            IceCandidate ic = new IceCandidate(sdpMid, sdpMLineIndex, sdp);

            if (callState == CallState.PUBLISHING || callState == CallState.PUBLISHED) {
                nbmWebRTCPeer.addRemoteIceCandidate(ic, "local");
            } else {
                nbmWebRTCPeer.addRemoteIceCandidate(ic, notification.getParam("endpointName").toString());
            }
        }

        // Somebody in the room published their video
        else if(notification.getMethod().equals(RoomListener.METHOD_PARTICIPANT_PUBLISHED)) {
            final String user = map.get("id").toString();
            userPublishList.put(user, true);

            if (mHandler != null)
                mHandler.postDelayed(offerWhenReady, 2000);
        }
    }

    @Override
    public void onRoomConnected() {
        if (kurentoRoomAPI.isWebSocketConnected()) {
            joinRoom();
        }
    }

    @Override
    public void onRoomDisconnected() {
        Toast.makeText(this, "RTC Disconnected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onInitialize() {
        nbmWebRTCPeer.generateOffer("local", false);
    }

    @Override
    public void onLocalSdpOfferGenerated(SessionDescription sessionDescription, NBMPeerConnection nbmPeerConnection) {
        if (callState == CallState.PUBLISHING || callState == CallState.PUBLISHED) {
            Log.d(TAG, "Sending PUBLISHING " + sessionDescription.type);
//            publishVideoRequestId = ++Constants.id;
//            kurentoRoomAPI.sendPublishVideo(sessionDescription.description, false, publishVideoRequestId);


            mHandler.postDelayed(offerWhenReady, 2000);

        } else { // Asking for remote user video
            Log.d(TAG, "Sending " + sessionDescription.type);
            publishVideoRequestId = ++Constants.id;
            String username = nbmPeerConnection.getConnectionId();

//            if (username.equalsIgnoreCase("5THRUCAMERA")) {
//                videoRequestUserMapping.put(publishVideoRequestId, username);
//                kurentoRoomAPI.sendReceiveVideoFrom(username, "webcam", sessionDescription.description, publishVideoRequestId);
//            }


            videoRequestUserMapping.put(publishVideoRequestId, username);
            kurentoRoomAPI.sendReceiveVideoFrom(username, "webcam", sessionDescription.description, publishVideoRequestId);

        }
    }

    @Override
    public void onLocalSdpAnswerGenerated(SessionDescription localSdpAnswer, NBMPeerConnection connection) {

    }

    @Override
    public void onIceCandidate(IceCandidate iceCandidate, NBMPeerConnection connection) {
        int sendIceCandidateRequestId = ++Constants.id;
        if (callState == CallState.PUBLISHING || callState == CallState.PUBLISHED){
            kurentoRoomAPI.sendOnIceCandidate(selfUsername, iceCandidate.sdp,
                    iceCandidate.sdpMid, Integer.toString(iceCandidate.sdpMLineIndex), sendIceCandidateRequestId);
        } else {
            kurentoRoomAPI.sendOnIceCandidate(connection.getConnectionId(), iceCandidate.sdp,
                    iceCandidate.sdpMid, Integer.toString(iceCandidate.sdpMLineIndex), sendIceCandidateRequestId);
        }
    }

    @Override
    public void onIceStatusChanged(PeerConnection.IceConnectionState state, NBMPeerConnection connection) {
        Log.i(TAG, "onIceStatusChanged");
    }

    @Override
    public void onRemoteStreamAdded(MediaStream mediaStream, NBMPeerConnection connection) {
        Log.i(TAG, "onRemoteStreamAdded");
        nbmWebRTCPeer.setActiveMasterStream(mediaStream);
        VideoFeedActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                loader.setVisibility(View.GONE);
            }//public void run() {
        });
    }

    @Override
    public void onRemoteStreamRemoved(MediaStream stream, NBMPeerConnection connection) {
        Log.i(TAG, "onRemoteStreamRemoved");
        VideoFeedActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(VideoFeedActivity.this, "Camera stream stopped", Toast.LENGTH_SHORT).show();
            }//public void run() {
        });
    }

    @Override
    public void onPeerConnectionError(String error) {

    }

    public void sendHelloMessage(DataChannel channel) {
        byte[] rawMessage = "Hello Peer!".getBytes(Charset.forName("UTF-8"));
        ByteBuffer directData = ByteBuffer.allocateDirect(rawMessage.length);
        directData.put(rawMessage);
        directData.flip();
        DataChannel.Buffer data = new DataChannel.Buffer(directData, false);
        channel.send(data);
    }

    @Override
    public void onDataChannel(DataChannel dataChannel, NBMPeerConnection connection) {

    }

    @Override
    public void onBufferedAmountChange(long l, NBMPeerConnection connection, DataChannel channel) {

    }

    @Override
    public void onStateChange(NBMPeerConnection connection, DataChannel channel) {
        Log.i(TAG, "[datachannel] DataChannel onStateChange: " + channel.state());
        if (channel.state() == DataChannel.State.OPEN) {
            sendHelloMessage(channel);
            Log.i(TAG, "[datachannel] Datachannel open, sending first hello");
        }
    }

    @Override
    public void onMessage(DataChannel.Buffer buffer, NBMPeerConnection connection, DataChannel channel) {
        Log.i(TAG, "[datachannel] Message received: " + buffer.toString());
        sendHelloMessage(channel);
    }


    //endregion

    private void logout() {
        if ((vlcVideoLibrary != null) && (vlcVideoLibrary.isPlaying())) {
            vlcVideoLibrary.vlcListener = null;
            vlcVideoLibrary.stop();
            vlcVideoLibrary = null;
        }

        SocketService.getInstance().disconnect();
        AppManager.removeSharedPreference("Token");
        AppManager.removeSharedPreference("RefreshToken");
        AppManager.removeSharedPreference("Terminals");
        AppManager.removeSharedPreference("SelectedOutlet");
//        AppManager.removeSharedPreference("SelectedTerminal");

        AppManager.removeSharedPreference("SelectedLane");

        startActivity(new Intent(VideoFeedActivity.this, LoginActivity.class));
    }
}
