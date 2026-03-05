package com.a5thru.a5thrupaymentapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.ActionBar;

import com.a5thru.a5thrupaymentapp.adapters.OutletListAdapter;
import com.a5thru.a5thrupaymentapp.models.Lane;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;
import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalType;
import com.a5thru.a5thrupaymentapp.models.response.GetResponse;
import com.a5thru.a5thrupaymentapp.services.HTTPService;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.github.ybq.android.spinkit.style.ThreeBounce;
import com.google.gson.Gson;

import java.util.ArrayList;

import butterknife.BindView;

/**
 * An example full-screen activity that shows and hides the system UI (i.e.
 * status bar and navigation/system bar) with user interaction.
 */
public class OutletSelectionActivity extends BaseActivity {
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

    @BindView(R.id.outletListView)
    ListView outletListView;

    @BindView(R.id.dummy_button)
    Button continueButton;

    ArrayList<Outlet> outlets;
    int selectedIndex;

    private ThreeBounce mChasingDotsDrawable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_outlet_selection);

        mVisible = true;
        mControlsView = findViewById(R.id.fullscreen_content_controls);
        mContentView = findViewById(R.id.fullscreen_content);


        // Set up the user interaction to manually show or hide the system UI.
        mContentView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle();
            }
        });

        // Upon interacting with UI controls, delay any scheduled hide()
        // operations to prevent the jarring behavior of controls going away
        // while interacting with the UI.
        findViewById(R.id.dummy_button).setOnTouchListener(mDelayHideTouchListener);

        outlets = new ArrayList<Outlet>();
        outlets = (ArrayList<Outlet>) getIntent().getSerializableExtra("Outlets");

        OutletListAdapter orderListAdapter = new OutletListAdapter(this, outlets);
        outletListView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        outletListView.setAdapter(orderListAdapter);

        AdapterView.OnItemClickListener adapterClickListener = new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> a, View v, final int position, long id) {

                OutletListAdapter.ViewHolder holder = (OutletListAdapter.ViewHolder) v.getTag();
                holder.selectionImageView.setVisibility(View.INVISIBLE);
                orderListAdapter.checkedListIndex = position;

                selectedIndex = position;

                outletListView.clearChoices();
                outletListView.requestLayout();

                orderListAdapter.notifyDataSetChanged();
            }
        };

        outletListView.setOnItemClickListener(adapterClickListener);

        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                continueButton.setText("Please Wait...");
                AppManager.setSharedPreference("SelectedOutlet", outlets.get(selectedIndex));

//                mChasingDotsDrawable = new ThreeBounce();
//                mChasingDotsDrawable.setBounds(0, 0, continueButton.getWidth(), continueButton.getHeight());
//                mChasingDotsDrawable.setColor(getResources().getColor(R.color.white));
//                continueButton.setCompoundDrawables(null, null, mChasingDotsDrawable, null);
//                mChasingDotsDrawable.start();

                String token = AppManager.getSharedPreference("Token", String.class, "");

/*
                HTTPService.getInstance().getTerminals(outlets.get(selectedIndex).id, new RequestListener<ArrayList<Terminal>>() {
                    @Override
                    public void onRequestComplete(ArrayList<Terminal> terminals) {
//                        mChasingDotsDrawable.stop();

                        ArrayList<Terminal> orderTerminals = new ArrayList<Terminal>();

                        if (BuildConfig.FLAVOR.equals("payment")) {
                            for (Terminal t: terminals) {
                                if (t.type == TerminalType.PAYMENT)
                                    orderTerminals.add(t);
                            }
                        }
                        else {
                            for (Terminal t: terminals) {
                                if (t.type == TerminalType.ORDER)
                                    orderTerminals.add(t);
                            }
                        }


                        Gson gson = new Gson();
                        String json = gson.toJson(terminals);
                        AppManager.setSharedPreference("Terminals", json);

                        Intent outletIntent = new Intent(OutletSelectionActivity.this, TerminalSelectionActivity.class);
                        outletIntent.putExtra("Terminals", orderTerminals);
                        outletIntent.putExtra("Outlet", outlets.get(selectedIndex));

                        startActivity(outletIntent);
                    }

                    @Override
                    public void onRequestFailed(String reason) {
//                        mChasingDotsDrawable.stop();

                        continueButton.setText("CONTINUE");
                    }
                });
*/


                HTTPService.getInstance().getLanes(outlets.get(selectedIndex).id, new RequestListener<GetResponse<Lane>>() {
                    @Override
                    public void onRequestComplete(GetResponse<Lane> resp) {
//                        mChasingDotsDrawable.stop();

                        ArrayList<Lane> orderTerminals = new ArrayList<Lane>();

                        if (getPackageName().contains("payment")) {
                            for (Lane t: resp.items) {
                                if (t.terminal.type == TerminalType.Payment)
                                    orderTerminals.add(t);
                            }
                        }
                        else {
                            for (Lane t: resp.items) {
                                if (t.terminal.type == TerminalType.Order)
                                    orderTerminals.add(t);
                            }
                        }


                        Gson gson = new Gson();
                        String json = gson.toJson(resp.items);
//                        AppManager.setSharedPreference("Terminals", json);
                        AppManager.setSharedPreference("Lanes", json);

                        Intent outletIntent = new Intent(OutletSelectionActivity.this, TerminalSelectionActivity.class);
//                        outletIntent.putExtra("Terminals", orderTerminals);
                        outletIntent.putExtra("Lanes", orderTerminals);
                        outletIntent.putExtra("Outlet", outlets.get(selectedIndex));

                        startActivity(outletIntent);
                    }

                    @Override
                    public void onRequestFailed(String reason) {
//                        mChasingDotsDrawable.stop();

                        continueButton.setText("CONTINUE");
                    }
                });

            }
        });
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        // Trigger the initial hide() shortly after the activity has been
        // created, to briefly hint to the user that UI controls
        // are available.
        delayedHide(100);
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
