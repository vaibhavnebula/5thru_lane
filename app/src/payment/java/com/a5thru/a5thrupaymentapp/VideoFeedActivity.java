package com.a5thru.a5thrupaymentapp;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.appcompat.app.ActionBar;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.a5thru.a5thrupaymentapp.models.AuthenticationListener;
import com.a5thru.a5thrupaymentapp.models.Camera;
import com.a5thru.a5thrupaymentapp.models.CameraVisit;
import com.a5thru.a5thrupaymentapp.models.Lane;
import com.a5thru.a5thrupaymentapp.models.MessageListener;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.PaymentStatus;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;
import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalType;
import com.a5thru.a5thrupaymentapp.models.VisitStatus;
import com.a5thru.a5thrupaymentapp.models.response.LoginResponse;
import com.a5thru.a5thrupaymentapp.services.HTTPService;
import com.a5thru.a5thrupaymentapp.services.SocketService;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.a5thru.a5thrupaymentapp.utilities.Constants;
import com.a5thru.a5thrupaymentapp.utilities.Utilities;
import com.github.ybq.android.spinkit.sprite.Sprite;
import com.github.ybq.android.spinkit.style.DoubleBounce;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.pedro.vlc.VlcListener;
import com.pedro.vlc.VlcVideoLibrary;

import com.pos.device.SDKException;
import com.pos.device.magcard.MagCardCallback;
import com.pos.device.magcard.MagCardReader;
import com.pos.device.magcard.MagneticCard;

import org.videolan.libvlc.IVLCVout;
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
import java.util.Arrays;
import java.util.Calendar;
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

    @BindView(R.id.settingsLayout)
    ConstraintLayout settingsLayout;

    @BindView(R.id.secCameraButton)
    Button secCameraButton;

    @BindView(R.id.logoutButton)
    Button logoutButton;

    @BindView(R.id.dismissButton)
    Button dismissButton;

    @BindView(R.id.paymentsBackgroundLayout)
    ConstraintLayout paymentsBackgroundLayout;

    @BindView(R.id.enterphonebutton)
    Button enterphonebutton;

    @BindView(R.id.enterphonelayout)
    LinearLayout enterphonelayout;

    @BindView(R.id.onebutton)
    Button onebutton;

    @BindView(R.id.twobutton)
    Button twobutton;

    @BindView(R.id.threebutton)
    Button threebutton;

    @BindView(R.id.fourbutton)
    Button fourbutton;

    @BindView(R.id.fivebutton)
    Button fivebutton;

    @BindView(R.id.sixbutton)
    Button sixbutton;

    @BindView(R.id.sevenbutton)
    Button sevenbutton;

    @BindView(R.id.eightbutton)
    Button eightbutton;

    @BindView(R.id.ninebutton)
    Button ninebutton;

    @BindView(R.id.deletebutton)
    Button deletebutton;

    @BindView(R.id.zerobutton)
    Button zerobutton;

    @BindView(R.id.savebutton)
    Button submitphonebutton;

    @BindView(R.id.phonetextview)
    TextView phonetextview;

    private CameraVisit message;
    private MagCardReader magCardReader;
    private String cameraFeedURL;
    String cameraGuid;
    String paymentWindowCameraID;

    Outlet selectedOutlet;
    Lane selectedTerminal;
    Camera selectedCamera;
    Camera paymentCamera;
    ArrayList<Terminal> terminals;
    Timer timerObj;

    //Demo mode
    private Boolean isDemoMode = true;
    private Boolean isPaymentCameraFeedSupported = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isDemoMode)
            setContentView(R.layout.activity_video_feed);
        else setContentView(R.layout.activity_rtc_feed_demo);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mVisible = true;
        mControlsView = findViewById(R.id.fullscreen_content_controls);
        mContentView = findViewById(R.id.fullscreen_content);

        hide();

        secCameraButton.setVisibility(View.GONE);
        // Set up the user interaction to manually show or hide the system UI.
        mContentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                toggle();
            }
        });
//
//        mContentView.setOnLongClickListener(new View.OnLongClickListener() {
//            @Override
//            public boolean onLongClick(View v) {
//                AppManager.removeSharedPreference("Merchant");
//
//                startActivity(new Intent(VideoFeedActivity.this, LoginActivity.class));
//                return true;
//            }
//        });

        secCameraButton.setVisibility(View.GONE);

        mContentView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {



                settingsLayout.setVisibility(View.VISIBLE);


                return true;
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        dismissButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                settingsLayout.setVisibility(View.GONE);
            }
        });

        enterphonebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (enterphonelayout.getVisibility() == View.VISIBLE) {
                    enterphonelayout.setVisibility(View.GONE);
                    readerStatusButton.setVisibility(View.VISIBLE);
                }
                else {
                    phonetextview.setText("+1");
                    readerStatusButton.setVisibility(View.GONE);
                    enterphonelayout.setVisibility(View.VISIBLE);
                }
            }
        });

        // Upon interacting with UI controls, delay any scheduled hide()
        // operations to prevent the jarring behavior of controls going away
        // while interacting with the UI.
//        findViewById(R.id.dummy_button).setOnTouchListener(mDelayHideTouchListener);

        initialize();

        keypadInitialize();

        if (!isDemoMode) {
            initializeVLCLibraryInstance();

            if (!vlcVideoLibrary.isPlaying()) {
                try {
                    Outlet loggedInMerchant = AppManager.getSharedPreference("Outlet", Outlet.class);

                    if ((loggedInMerchant.getCameras() != null) && !(loggedInMerchant.getCameras().size() > 0)) {
                        cameraFeedURL = "";
                    }
                    else {
                        Camera selectedCamera = AppManager.getSharedPreference("Camera", Camera.class, null);
                        cameraFeedURL = selectedCamera.rtspUrl;
                    }

                    vlcVideoLibrary.play(cameraFeedURL);
                }
                catch (Exception e) {

                }
            }
        }
        else {
            if (!isPaymentCameraFeedSupported) {
                paymentsBackgroundLayout.setVisibility(View.VISIBLE);
                loader.setVisibility(View.GONE);
            }
            else {
                paymentsBackgroundLayout.setVisibility(View.GONE);
            }





//            String message = "Camera " + cameraGuid + " selected";
//            Toast.makeText(VideoFeedActivity.this, message, Toast.LENGTH_SHORT).show();

//            cameraTextView.setText("UCAM " + cameraGuid);

            selfUsername = Utilities.generateNewID();

//            selfUsername =  loggedInMerchant.getCameraDetails().get(camera).getCameraGuid();

            if (isPaymentCameraFeedSupported) {
                this.instantiateKurentoModules();
            }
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
                            AppManager.setSharedPreference("Token", response.accessToken);
                            AppManager.setSharedPreference("RefreshToken", response.refresh_token);
                        }

                        @Override
                        public void onAuthenticationFailed(String error) {
                            logout();
                        }
                    });
                }
            }
        };
        timerObj.schedule(timerTaskObj, 0, 60000*50);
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
            if (t.terminal.type == TerminalType.PAYMENT) {
                paymentWindowCameraID = t.camera.assignedId;
                break;
            }
        }

        String token = AppManager.getSharedPreference("Token", String.class, "");
        SocketService.getInstance().connect(selectedOutlet, token);
    }

    private void initializeVLCLibraryInstance() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);


        String[] videoOptions = new String[]{":fullscreen"};

        vlcVideoLibrary = new VlcVideoLibrary(this, this, (SurfaceView) mContentView);
        vlcVideoLibrary.setOptions(Arrays.asList(videoOptions));
        vlcVideoLibrary.displayMetrics = displayMetrics;
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (!isDemoMode) {
            if (vlcVideoLibrary.isPlaying()) {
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
                initializeVLCLibraryInstance();

                if (!vlcVideoLibrary.isPlaying()) {
                    loader.setVisibility(View.VISIBLE);
//                vlcVideoLibrary.play("rtsp://admin:admin@24.72.109.101:8787");
                    vlcVideoLibrary.play(cameraFeedURL);
                }
            }
        }

        String token = AppManager.getSharedPreference("Token", String.class, "");
        SocketService.getInstance().connect(selectedOutlet, token);

        String refreshtoken = AppManager.getSharedPreference("RefreshToken", String.class, "");

        if (!TextUtils.isEmpty(refreshtoken)) {
            HTTPService.getInstance().refreshToken(refreshtoken, new AuthenticationListener<LoginResponse>() {
                @Override
                public void onAuthenticationComplete(LoginResponse response) {
                    AppManager.setSharedPreference("Token", response.accessToken);
                    AppManager.setSharedPreference("RefreshToken", response.refresh_token);
                }

                @Override
                public void onAuthenticationFailed(String error) {
                    logout();
                }
            });
        }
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
        Toast.makeText(this, "Error, make sure your endpoint is correct", Toast.LENGTH_SHORT).show();
        vlcVideoLibrary.stop();
    }

    @Override
    public void onBuffering(MediaPlayer.Event event) {
        Log.i("EVENT", "buffering ---- " + Float.toString(event.getBuffering()));

        if (event.getBuffering() > 98) {
//            loader.
            loader.setVisibility(View.GONE);
        }

//        Toast.makeText(this, "Stream Started", Toast.LENGTH_SHORT).show();
    }



    private void initializeSubscribers() {
        SocketService.getInstance().addMessageListener(messageListener);
    }

    private void displayPaymentView() {
        paymentLayout.setVisibility(View.VISIBLE);

        byte[] decodedString = Base64.decode(message.image, Base64.DEFAULT);
        Bitmap decodedImage = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

        backgroundImageView.setImageBitmap(decodedImage);

        if (message.customer.paymentPreApproved) {

            if (message.customer.cardExpired) {
                statusTextView.setText("Card Expired");

                readerStatusButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        initializeMagReader();
                    }
                });

                initializeMagReader();

                notificationTextView.setText("SWIPE CARD");
                notificationTextView.setTextColor(Color.parseColor("#ffffff"));
            }
            else {
                statusTextView.setText("Pre-Approved");
                notificationTextView.setText("No Payment Needed");
                notificationTextView.setTextColor(Color.parseColor("#ff8333"));

                enterphonebutton.setVisibility(View.VISIBLE);

            }
        }
        else {
            readerStatusButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    initializeMagReader();
                }
            });

            initializeMagReader();

            statusTextView.setText("New Customer");
            notificationTextView.setText("SWIPE CARD");
            notificationTextView.setTextColor(Color.parseColor("#ffffff"));
        }
    }

    private void initializeMagReader() {
        try {
            readerStatusButton.setClickable(false);
            readerStatusButton.setBackgroundDrawable(getDrawable(R.drawable.reader_ready));

            magCardReader = null;
            magCardReader = MagCardReader.getInstance();

            int timeout = 300;
            magCardReader.startSearchCard(timeout*1000, new MagCardCallback() {

                @Override
                public void onSearchResult(int arg0, MagneticCard arg1) {
                    if (arg1 != null) {
                        if (arg1.getTrackInfos(MagneticCard.TRACK_2).getState() == 0) {
                            notificationTextView.setText("SAVING CARD");

                            String dataTrack1 = arg1.getTrackInfos(MagneticCard.TRACK_2).getData();

                            String[] d = dataTrack1.split("\\=");

                            String expiryMonth = d[1].substring(2, 4);
                            String expiryYear = d[1].substring(0, 2);
                            String maskedPAN = d[0];

                            String cardholderName = "";
                            try {
                                String dataTrack2 = arg1.getTrackInfos(MagneticCard.TRACK_1).getData();

                                if (!TextUtils.isEmpty(dataTrack2)) {
                                    String s = dataTrack2;

                                    s = s.substring(s.indexOf("^") + 1);
                                    s = s.substring(0, s.indexOf("^"));

                                    if (s.contains("/")) {
                                        String[] a = s.split("\\/");

                                        //First name appears after /
                                        if ((a != null) && a.length > 1) {
                                            if (!TextUtils.isEmpty(a[1])) {
                                                cardholderName = a[1];
                                            }
                                        }
                                    }
                                    else if (s.contains(" ")) {
                                        String[] a = s.split("\\ ");


                                        if ((a != null) && a.length > 0) {
                                            if (!TextUtils.isEmpty(a[0])) {
                                                cardholderName = a[0];
                                            }
                                        }
                                    }
                                }
                            }
                            catch (Exception e) {

                            }

                            if (dataTrack1 != null)
                                HTTPService.getInstance().saveCardTrackData(maskedPAN, VideoFeedActivity.this.message.customer.id, expiryMonth, expiryYear, cardholderName, new RequestListener<Boolean>() {
                                    @Override
                                    public void onRequestComplete(Boolean response) {
                                        notificationTextView.setText("CARD SAVED");
                                        notificationTextView.setTextColor(Color.parseColor("#4caf50"));

                                        unsubscribeAndFinish(true);
                                    }

                                    @Override
                                    public void onRequestFailed(String reason) {
                                        Log.i("CARD SAVE FAILURE", reason);

                                        notificationTextView.setText("CARD SAVED");
                                        notificationTextView.setTextColor(Color.parseColor("#4caf50"));

                                        unsubscribeAndFinish(true);
                                    }
                                });
                        }
                        else {
//                            notificationTextView.setText("SWIPE AGAIN");

                            String expiryMonth = "12";
                            String expiryYear = "22";
                            String maskedPAN = "5413330089604111";
                            String cardholderName = "";

                            HTTPService.getInstance().saveCardTrackData(maskedPAN, VideoFeedActivity.this.message.customer.id, expiryMonth, expiryYear, cardholderName, new RequestListener<Boolean>() {
                                @Override
                                public void onRequestComplete(Boolean response) {
                                    notificationTextView.setText("CARD SAVED");
                                    notificationTextView.setTextColor(Color.parseColor("#4caf50"));

                                    unsubscribeAndFinish(true);
                                }

                                @Override
                                public void onRequestFailed(String reason) {
                                    Log.i("CARD SAVE FAILURE", reason);

                                    notificationTextView.setText("CARD SAVED");
                                    notificationTextView.setTextColor(Color.parseColor("#4caf50"));

                                    unsubscribeAndFinish(true);
                                }
                            });
                        }
                    }
                    else {
                        if (arg0 != 0) {
                            readerStatusButton.setClickable(true);
                            readerStatusButton.setBackgroundDrawable(getDrawable(R.drawable.reader_stopped));
                        }
                    }

                    stopMagCard();
                }
            });
        }
        catch (Exception e) {
            Log.e(TAG, e.getLocalizedMessage());
        }

    }

    void stopMagCard(){
        if(magCardReader!=null){
            try {
                magCardReader.stopSearchCard();
                Log.d(TAG, "search MAG CARD READER STOPPED");
            } catch (SDKException e) {
                Log.d(TAG, "magCardReader.stopSearchCard SDKException "+e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private MessageListener messageListener = new MessageListener() {
        @Override
        public void onMessageReceived(final CameraVisit message) {

            if ((VideoFeedActivity.this.message != null) && (VideoFeedActivity.this.message.status == message.status) && message.customer.id.equalsIgnoreCase(VideoFeedActivity.this.message.customer.id)) {
                return;
            }

            if (!message.cameraId.equalsIgnoreCase(paymentWindowCameraID)) {
                return;
            }

//            if (!message.getUserDetails().getActive()) {
//                return;
//            }

            VideoFeedActivity.this.message = message;

            if ((message.status == VisitStatus.PAYMENT_COMPLETE) || (message.status == VisitStatus.PAYMENT_STARTED) || (message.status == VisitStatus.PAYMENT_DECLINED)) {
                if (message.status == VisitStatus.PAYMENT_COMPLETE) {
                    notificationTextView.setText("PAYMENT COMPLETE");
                    notificationTextView.setTextColor(Color.parseColor("#4caf50"));

                    unsubscribeAndFinish(true);
                }

                if (message.status == VisitStatus.PAYMENT_DECLINED) {
                    notificationTextView.setText("PAYMENT CANCELLED BY CUSTOMER");
                    notificationTextView.setTextColor(Color.parseColor("#8B0000"));

                    unsubscribeAndFinish(true);
                }

                if (message.status == VisitStatus.PAYMENT_STARTED) {
                    notificationTextView.setText("PAYMENT IN PROGRESS");
                    notificationTextView.setTextColor(Color.parseColor("#ff8333"));
                }

                enterphonebutton.setVisibility(View.GONE);
            }
            else {
                displayPaymentView();
            }

        }
    };

    private void unsubscribeAndFinish(boolean delay) {
//        if (messageListener != null)
//            SocketService.getInstance().removeMessageListener(messageListener);


        if (delay) {
            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    message = null;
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
//            paymentsBackgroundLayout.setOnLongClickListener(new View.OnLongClickListener() {
//                @Override
//                public boolean onLongClick(View v) {
//
//
//
//                    settingsLayout.setVisibility(View.VISIBLE);
//
//                    return true;
//                }
//            });

            masterView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {



                    settingsLayout.setVisibility(View.VISIBLE);

                    return true;
                }
            });

            if (isPaymentCameraFeedSupported) {
                if (!kurentoRoomAPI.isWebSocketConnected()) {
                    Log.i(TAG, "Connecting to room at " + wsUri);
                    kurentoRoomAPI.connectWebSocket();
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "onDestroy");

        if (isDemoMode) {
            if (isPaymentCameraFeedSupported) {
                if (kurentoRoomAPI.isWebSocketConnected()) {
                    kurentoRoomAPI.sendLeaveRoom(indexNumber);
                    kurentoRoomAPI.disconnectWebSocket();
                }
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
        Log.i(TAG, "Joinroom: User: " + selfUsername + ", Room: " + Constants.ROOM_NAME_PAYMENTS + " id:" + indexNumber);
        if (kurentoRoomAPI.isWebSocketConnected()) {
            kurentoRoomAPI.sendJoinRoom(selfUsername, Constants.ROOM_NAME_PAYMENTS, true, indexNumber);

            final Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    startCall();
                }
            }, 500);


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

    private void keypadInitialize() {
        onebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "1");
            }
        });

        twobutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "2");
            }
        });

        threebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "3");
            }
        });

        fourbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "4");
            }
        });

        fivebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "5");
            }
        });

        sixbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "6");
            }
        });

        sevenbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "7");
            }
        });

        eightbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "8");
            }
        });

        ninebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "9");
            }
        });

        zerobutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText(phonetextview.getText().toString() + "0");
            }
        });

        deletebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                phonetextview.setText("+1");
            }
        });

        submitphonebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                HTTPService.getInstance().updateCustomerPhoneNumber(phonetextview.getText().toString(), message.customer.id, new RequestListener<Boolean>() {
                    @Override
                    public void onRequestComplete(Boolean response) {
                        enterphonelayout.setVisibility(View.GONE);
                        readerStatusButton.setVisibility(View.VISIBLE);
                        Toast.makeText(VideoFeedActivity.this, "Customer Phone Number saved", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onRequestFailed(String reason) {
                        enterphonelayout.setVisibility(View.GONE);

                        Toast.makeText(VideoFeedActivity.this, "Some error occured", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void logout() {
        AppManager.removeSharedPreference("Token");
        AppManager.removeSharedPreference("RefreshToken");
        AppManager.removeSharedPreference("Terminals");
        AppManager.removeSharedPreference("SelectedOutlet");
//        AppManager.removeSharedPreference("SelectedTerminal");

        AppManager.removeSharedPreference("SelectedLane");

        startActivity(new Intent(VideoFeedActivity.this, LoginActivity.class));
    }
}
