package com.a5thru.a5thrupaymentapp.models;

/**
 * Created by ankit on 24/1/19.
 */

public interface AuthenticationListener<T> {
    public void onAuthenticationComplete(final T response);
    public void onAuthenticationFailed(String error);
}
