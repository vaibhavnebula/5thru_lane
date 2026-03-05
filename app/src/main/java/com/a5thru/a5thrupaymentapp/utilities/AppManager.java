package com.a5thru.a5thrupaymentapp.utilities;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by ankit on 24/1/19.
 */

public final class AppManager {
    private static Context context;
    private static Application application;

    public static boolean AUTO_POPULATE = false;

    public static void initialize(Application ctx)
    {
        context = ctx;
    }

    public static String getCurrentDateInRequiredFormat() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    public static void setSharedPreference(String name, String value)
    {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context); // getSharedPreferences( TAG, Context.MODE_PRIVATE );
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(name, value);
        editor.commit();
    }

    public static void setSharedPreference(String name, Object value)
    {
        Gson gson = new Gson();
        String json = gson.toJson(value);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context); // getSharedPreferences( TAG, Context.MODE_PRIVATE );
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(name, json);
        editor.commit();
    }

    public static void setSharedPreference(String name, boolean value)
    {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(name, value);
        editor.commit();
    }

    public static String getSharedPreference(String name)
    {
        return PreferenceManager.getDefaultSharedPreferences(context).getString(name, null);
    }

    public static <T> T getSharedPreference(String name, Class<T> clazz)
    {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        if (clazz == String.class)
            return (T)sharedPreferences.getString(name, null);
        else if (clazz == boolean.class || clazz == Boolean.class)
            return (T)(Boolean)sharedPreferences.getBoolean(name, false);
        else if (clazz == int.class || clazz == Integer.class)
            return (T)(Integer)sharedPreferences.getInt(name, 0);
        else if (clazz instanceof Object) {
            String pref = sharedPreferences.getString(name, null);

            if (pref != null) {
                Gson gson = new Gson();
                return gson.fromJson(pref, clazz);
            }
            else return null;
        }
        else
            throw new IllegalArgumentException("Cannot convert preference to " + clazz.getName());
    }

    public static <T> T getSharedPreference(String name, Class<T> clazz, T defaultIfNull)
    {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        if (clazz == String.class)
            return (T)sharedPreferences.getString(name, null);
        else if (clazz == boolean.class || clazz == Boolean.class)
            return (T)(Boolean)sharedPreferences.getBoolean(name, false);
        else if (clazz == int.class || clazz == Integer.class)
            return (T)(Integer)sharedPreferences.getInt(name, 0);
        else if (clazz instanceof Object) {
            String pref = sharedPreferences.getString(name, null);

            if (pref != null) {
                Gson gson = new Gson();
                return gson.fromJson(pref, clazz);
            }
            else return defaultIfNull;
        }
        else
            throw new IllegalArgumentException("Cannot convert preference to " + clazz.getName());
    }

    public static void removeSharedPreference(String name) {
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        settings.edit().remove(name).apply();
    }

    public static void removeAllSharedPreference() {
        SharedPreferences settings = PreferenceManager.getDefaultSharedPreferences(context);
        settings.edit().clear().apply();
    }

    public static Context getContext() {
        return context;
    }

    public static void setContext(Context context) {
        AppManager.context = context;
    }
}
