package com.a5thru.a5thrupaymentapp;

//import android.support.v7.app.AppCompatActivity;
import android.view.KeyEvent;

import androidx.appcompat.app.AppCompatActivity;

import butterknife.ButterKnife;

/**
 * Created by ankit on 24/1/19.
 */

public class BaseActivity extends AppCompatActivity {

    protected static final String TAG="5THRU";

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);

        ButterKnife.bind(this);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        // Prevent back key when starting app.
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // Do nothing if we're suppressing the back button.
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }
}
