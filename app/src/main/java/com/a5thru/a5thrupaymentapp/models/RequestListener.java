package com.a5thru.a5thrupaymentapp.models;

/**
 * Created by ankit on 25/1/19.
 */

public interface RequestListener<T> {
    void onRequestComplete(final T response);
    void onRequestFailed (final String reason);
}
