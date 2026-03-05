package com.a5thru.a5thrupaymentapp;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = getInstrumentation().getTargetContext();
        assertEquals("com.d5thru.d5thru.order", appContext.getPackageName());
        // Note: Use your actual expected package ID based on your flavor
        // For "payment" flavor: com.d5thru.d5thru.order
        // For "upsell" flavor: com.d5thru.d5thru.lpr
        // For "lane" flavor: com.d5thru.d5thru.lane
    }
}