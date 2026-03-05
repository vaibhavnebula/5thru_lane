package com.a5thru.a5thrupaymentapp;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.CardEmulation;
import android.os.Looper;
import androidx.appcompat.app.ActionBar;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.a5thru.a5thrupaymentapp.adapters.BooleanTypeAdapter;
import com.a5thru.a5thrupaymentapp.models.MessageListener;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.services.HTTPService;
import com.a5thru.a5thrupaymentapp.services.PaymentService;
import com.a5thru.a5thrupaymentapp.services.SocketService;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import butterknife.BindView;

//import com.pos.device.SDKException;
//import com.pos.device.magcard.MagCardCallback;
//import com.pos.device.magcard.MagCardReader;
//import com.pos.device.magcard.MagneticCard;
//import com.pos.device.picc.PiccReader;
//import com.pos.device.picc.PiccReaderCallback;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class PaymentActivity extends BaseActivity {
    /**
//     * Whether or not the system UI should be auto-hidden after
//     * {@link #AUTO_HIDE_DELAY_MILLIS} milliseconds.
//     */
//    private static final boolean AUTO_HIDE = true;
//
//    /**
//     * If {@link #AUTO_HIDE} is set, the number of milliseconds to wait after
//     * user interaction before hiding the system UI.
//     */
//    private static final int AUTO_HIDE_DELAY_MILLIS = 3000;
//
//    /**
//     * Some older devices needs a small delay between UI widget updates
//     * and a change of the status and navigation bar.
//     */
//    private static final int UI_ANIMATION_DELAY = 300;
//    private final Handler mHideHandler = new Handler();
//    private View mContentView;
//    private final Runnable mHidePart2Runnable = new Runnable() {
//        @SuppressLint("InlinedApi")
//        @Override
//        public void run() {
//            // Delayed removal of status and navigation bar
//
//            // Note that some of these constants are new as of API 16 (Jelly Bean)
//            // and API 19 (KitKat). It is safe to use them, as they are inlined
//            // at compile-time and do nothing on earlier devices.
//            mContentView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LOW_PROFILE
//                    | View.SYSTEM_UI_FLAG_FULLSCREEN
//                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
//        }
//    };
//    private View mControlsView;
//    private final Runnable mShowPart2Runnable = new Runnable() {
//        @Override
//        public void run() {
//            // Delayed display of UI elements
//            ActionBar actionBar = getSupportActionBar();
//            if (actionBar != null) {
//                actionBar.show();
//            }
//            mControlsView.setVisibility(View.VISIBLE);
//        }
//    };
//    private boolean mVisible;
//    private final Runnable mHideRunnable = new Runnable() {
//        @Override
//        public void run() {
//            hide();
//        }
//    };
//    /**
//     * Touch listener to use for in-layout UI controls to delay hiding the
//     * system UI. This is to prevent the jarring behavior of controls going away
//     * while interacting with activity UI.
//     */
//    private final View.OnTouchListener mDelayHideTouchListener = new View.OnTouchListener() {
//        @Override
//        public boolean onTouch(View view, MotionEvent motionEvent) {
//            if (AUTO_HIDE) {
//                delayedHide(AUTO_HIDE_DELAY_MILLIS);
//            }
//            return false;
//        }
//    };
//
//    @BindView(R.id.backgroundImageView)
//    ImageView backgroundImageView;
//
//    @BindView(R.id.statusTextView)
//    TextView statusTextView;
//
//    @BindView(R.id.notificationTextView) TextView notificationTextView;
//
//    @BindView(R.id.readerStatusButton)
//    Button readerStatusButton;
//
//    private Message message;
////    private MagCardReader magCardReader;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        setContentView(R.layout.activity_payment);
//
//        mVisible = true;
//        mControlsView = findViewById(R.id.fullscreen_content_controls);
//        mContentView = findViewById(R.id.fullscreen_content);
//
//        hide();
//
//        // Set up the user interaction to manually show or hide the system UI.
//        mContentView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
////                toggle();
//            }
//        });
//
//        // Upon interacting with UI controls, delay any scheduled hide()
//        // operations to prevent the jarring behavior of controls going away
//        // while interacting with the UI.
////        findViewById(R.id.dummy_button).setOnTouchListener(mDelayHideTouchListener);
//
//        try {
//            GsonBuilder builder = new GsonBuilder();
//            builder.registerTypeAdapter(Boolean.class, new BooleanTypeAdapter());
//            Gson gson = builder.create();
//
//            message = gson.fromJson(getIntent().getExtras().getString("Message"), Message.class);
//
//            byte[] decodedString = Base64.decode(message.getVehicleInfo().getFrontImage(), Base64.DEFAULT);
//            Bitmap decodedImage = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
//
//            backgroundImageView.setImageBitmap(decodedImage);
//        }
//        catch (Exception e) {
//            Log.e("", e.getLocalizedMessage());
//        }
//
//        initializeViews();
//
////        initializeHCE();
//
//        initializeSubscribers();
//    }
//
//    private void initializeSubscribers() {
//        SocketService.getInstance().addMessageListener(messageListener);
//    }
//
//    private void initializeViews() {
//        if ((message.getPaymentDetails() != null) && !TextUtils.isEmpty(message.getPaymentDetails().getTrackData())) {
//            statusTextView.setText("Payment Authorized");
//            notificationTextView.setText("TAP NOW");
//            notificationTextView.setTextColor(Color.parseColor("#ff8333"));
//        }
//        else if ((message.getPaymentDetails() != null) && !TextUtils.isEmpty(message.getPaymentDetails().getMaskedPAN()) && !TextUtils.isEmpty(message.getPaymentDetails().getCvv())) {
//            statusTextView.setText("Payment Authorized");
//            notificationTextView.setText("PROCESSING PAYMENT");
//            notificationTextView.setTextColor(Color.parseColor("#ff8333"));
//        }
//        else {
//            readerStatusButton.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    initializeMagReader();
//                }
//            });
//
//            initializeMagReader();
//
//            statusTextView.setText("New Customer");
//            notificationTextView.setText("SWIPE CARD");
//        }
//    }
//
//    private void initializeMagReader() {
//        try {
//            readerStatusButton.setClickable(false);
//            readerStatusButton.setBackgroundDrawable(getDrawable(R.drawable.reader_ready));
//
//            magCardReader = null;
//            magCardReader = MagCardReader.getInstance();
//
//            int timeout = 300;
//            magCardReader.startSearchCard(timeout*1000, new MagCardCallback() {
//
//                @Override
//                public void onSearchResult(int arg0, MagneticCard arg1) {
//                    if (arg1 != null) {
//                        if (arg1.getTrackInfos(MagneticCard.TRACK_2).getState() == 0) {
//                            String dataTrack1 = arg1.getTrackInfos(MagneticCard.TRACK_2).getData();
//
//                            if (dataTrack1 != null)
//                                HTTPService.getInstance().saveCardTrackData(dataTrack1, dataTrack1, new RequestListener<Boolean>() {
//                                    @Override
//                                    public void onRequestComplete(Boolean response) {
//                                        notificationTextView.setText("CARD SAVED");
//                                        notificationTextView.setTextColor(Color.parseColor("#4caf50"));
//
//                                        unsubscribeAndFinish(true);
//                                    }
//
//                                    @Override
//                                    public void onRequestFailed(String reason) {
//                                        Log.i("", "");
//
//                                    }
//                                });
//                        }
//                        else {
//                            notificationTextView.setText("SWIPE AGAIN");
//                        }
//                    }
//                    else {
//                        if (arg0 != 0) {
//                            readerStatusButton.setClickable(true);
//                            readerStatusButton.setBackgroundDrawable(getDrawable(R.drawable.reader_stopped));
//                        }
//                    }
//
//                    stopMagCard();
//                }
//            });
//        }
//        catch (Exception e) {
//            Log.e(TAG, e.getLocalizedMessage());
//        }
//
//    }
//
//    void stopMagCard(){
//        if(magCardReader!=null){
//            try {
//                magCardReader.stopSearchCard();
//                Log.d(TAG, "search MAG CARD READER STOPPED");
//            } catch (SDKException e) {
//                Log.d(TAG, "magCardReader.stopSearchCard SDKException "+e.getMessage());
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void initializeNFCReader() {
//        try {
//            PiccReader.getInstance().reset();
//            PiccReader.getInstance().startSearchCard(0, new PiccReaderCallback() {
//                @Override
//                public void onSearchResult(int i, int i1) {
//
//                }
//            });
//        }
//        catch (Exception e) {
//
//        }
//    }
//
//    private void initializeHCE() {
//        CardEmulation cardEmulationManager = CardEmulation.getInstance(NfcAdapter.getDefaultAdapter(this));
//        ComponentName paymentServiceComponent =
//                new ComponentName(getApplicationContext(), PaymentService.class.getCanonicalName());
//
//        if (!cardEmulationManager.isDefaultServiceForCategory(paymentServiceComponent, CardEmulation.CATEGORY_PAYMENT)) {
//            Intent intent = new Intent(CardEmulation.ACTION_CHANGE_DEFAULT);
//            intent.putExtra(CardEmulation.EXTRA_CATEGORY, CardEmulation.CATEGORY_PAYMENT);
//            intent.putExtra(CardEmulation.EXTRA_SERVICE_COMPONENT, paymentServiceComponent);
//            startActivityForResult(intent, 0);
//            Log.i(TAG, "onCreate: Requested Android to make SwipeYours the default payment app");
//        } else {
//            Log.i(TAG, "onCreate: SwipeYours is the default NFC payment app");
//        }
//    }
//
//    private void toggle() {
//        if (mVisible) {
//            hide();
//        } else {
//            show();
//        }
//    }
//
//    private void hide() {
//        // Hide UI first
//        ActionBar actionBar = getSupportActionBar();
//        if (actionBar != null) {
//            actionBar.hide();
//        }
//        mControlsView.setVisibility(View.GONE);
//        mVisible = false;
//
//        // Schedule a runnable to remove the status and navigation bar after a delay
//        mHideHandler.removeCallbacks(mShowPart2Runnable);
//        mHideHandler.postDelayed(mHidePart2Runnable, UI_ANIMATION_DELAY);
//    }
//
//    @SuppressLint("InlinedApi")
//    private void show() {
//        // Show the system bar
//        mContentView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
//        mVisible = true;
//
//        // Schedule a runnable to display UI elements after a delay
//        mHideHandler.removeCallbacks(mHidePart2Runnable);
//        mHideHandler.postDelayed(mShowPart2Runnable, UI_ANIMATION_DELAY);
//    }
//
//    /**
//     * Schedules a call to hide() in delay milliseconds, canceling any
//     * previously scheduled calls.
//     */
//    private void delayedHide(int delayMillis) {
//        mHideHandler.removeCallbacks(mHideRunnable);
//        mHideHandler.postDelayed(mHideRunnable, delayMillis);
//    }
//
//    private MessageListener messageListener = new MessageListener() {
//        @Override
//        public void onMessageReceived(final Message message) {
//            if (message.getUpdate() != null && (message.getUpdate())) {
//                if (message.getPaymentStatus().equalsIgnoreCase("Done")) {
//                    notificationTextView.setText("PAYMENT COMPLETE");
//                    notificationTextView.setTextColor(Color.parseColor("#4caf50"));
//
//                    unsubscribeAndFinish(true);
//                }
//
//                if (message.getPaymentStatus().equalsIgnoreCase("Started")) {
//                    notificationTextView.setText("PAYMENT IN PROGRESS");
//                    notificationTextView.setTextColor(Color.parseColor("#4caf50"));
//
//                    unsubscribeAndFinish(true);
//                }
//            }
//            else {
//                unsubscribeAndFinish(false);
//            }
//
//        }
//    };
//
//    private void unsubscribeAndFinish(boolean delay) {
//        if (messageListener != null)
//            SocketService.getInstance().removeMessageListener(messageListener);
//
//
//        if (delay) {
//            final Handler handler = new Handler();
//            handler.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    finish();
//
//                }
//            }, 4000);
//        }
//        else {
//            finish();
//        }
//
//    }
}
