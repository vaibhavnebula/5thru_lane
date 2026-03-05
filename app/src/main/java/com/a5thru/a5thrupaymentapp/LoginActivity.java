package com.a5thru.a5thrupaymentapp;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.a5thru.a5thrupaymentapp.models.AuthenticationListener;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.models.response.GetResponse;
import com.a5thru.a5thrupaymentapp.models.response.LoginResponse;
import com.a5thru.a5thrupaymentapp.services.HTTPService;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.github.ybq.android.spinkit.style.ThreeBounce;
import com.google.gson.Gson;
//import com.libizo.CustomEditText;
import android.widget.EditText;

import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;

import java.lang.reflect.Array;
import java.util.ArrayList;

import butterknife.BindView;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class LoginActivity extends BaseActivity {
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
        }
    };
    private View mControlsView;
    private final Runnable mShowPart2Runnable = new Runnable() {
        @Override
        public void run() {
            // Delayed display of UI elements
            ActionBar actionBar = getActionBar();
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

    @BindView(R.id.loginButton) Button loginButton;
    @BindView(R.id.usernameEditText) EditText usernameEditText;;
    @BindView(R.id.passwordEditText) EditText passwordEditText;;
    @BindView(R.id.statusTextView)
    ImageView statusTextView;

    private ThreeBounce mChasingDotsDrawable;

    private boolean isSecondaryCameraSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        mVisible = true;
        mControlsView = findViewById(R.id.fullscreen_content_controls);
        mContentView = findViewById(R.id.fullscreen_content);


        // Set up the user interaction to manually show or hide the system UI.
        mContentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                toggle();
            }
        });

        hide();

        initializeSubscribers();


        statusTextView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (getPackageName().contains("payment")) {
                    return false;
                }

                return true;
            }
        });
    }

    private void initializeSubscribers() {
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                loginButton.setText("");

                mChasingDotsDrawable = new ThreeBounce();
                mChasingDotsDrawable.setBounds(0, 0, loginButton.getWidth(), loginButton.getHeight());
                mChasingDotsDrawable.setColor(getResources().getColor(R.color.colorAccent));
                loginButton.setCompoundDrawables(null, null, mChasingDotsDrawable, null);
                mChasingDotsDrawable.start();

                String username = !TextUtils.isEmpty(usernameEditText.getText()) ? usernameEditText.getText().toString() : "";
                String password = !TextUtils.isEmpty(passwordEditText.getText()) ? passwordEditText.getText().toString() : "";

                HTTPService.getInstance().login(username, password, new AuthenticationListener<LoginResponse>() {
                    @Override
                    public void onAuthenticationComplete(LoginResponse response) {

                        AppManager.setSharedPreference(".n", username);
                        AppManager.setSharedPreference(".t", password);

                        AppManager.setSharedPreference("Token", response.access_token);
                        AppManager.setSharedPreference("RefreshToken", response.refresh_token);

                        HTTPService.getInstance().getOutlets(new RequestListener<GetResponse<Outlet>>() {
                            @Override
                            public void onRequestComplete(GetResponse<Outlet> resp) {


//                        AppManager.setSharedPreference("Camera", response.getOutlet().getCameras().get(0));

//                                startActivity(new Intent(LoginActivity.this, VideoFeedActivity.class));

                                Gson gson = new Gson();
                                String json = gson.toJson(resp.items);
//                                AppManager.setSharedPreference("Outlets", json);

                                Intent outletIntent = new Intent(LoginActivity.this, OutletSelectionActivity.class);
                                outletIntent.putExtra("Outlets", (ArrayList<Outlet>)resp.items);

                                startActivity(outletIntent);
                            }

                            @Override
                            public void onRequestFailed(String reason) {

                            }
                        });
                    }

                    @Override
                    public void onAuthenticationFailed(final String error) {

                        Handler mainHandler = new Handler(Looper.getMainLooper());

                        Runnable myRunnable = new Runnable() {
                            @Override
                            public void run() {
                                mChasingDotsDrawable.stop();

                                loginButton.setCompoundDrawables(null, null, null, null);
                                loginButton.setText("SIGN IN");
                                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();

                            }
                        };
                        mainHandler.post(myRunnable);

                    }
                });
            }
        });

        KeyboardVisibilityEvent.setEventListener(
                this,
                new KeyboardVisibilityEventListener() {
                    @Override
                    public void onVisibilityChanged(boolean isOpen) {
                        if (!isOpen) {
                            hide();
                        }
                    }
                });

        /*usernameEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER) {
                    hide();
                    return true;
                } else {
                    return false;
                }
            }
        });

        passwordEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER) {
                    hide();
                    return true;
                } else {
                    return false;
                }
            }
        });*/
    }

    private void toggle() {
        if (mVisible) {
            hide();
        } else {
            show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        hide();
    }

    private void hide() {
        // Hide UI first
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
        mControlsView.setVisibility(View.GONE);
        mVisible = false;

        // Schedule a runnable to remove the status and navigation bar after a delay
        mHideHandler.removeCallbacks(mShowPart2Runnable);
        mHideHandler.postDelayed(mHidePart2Runnable, 0);
    }

    @SuppressLint("InlinedApi")
    private void show() {
        // Show the system bar
        mContentView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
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
}
