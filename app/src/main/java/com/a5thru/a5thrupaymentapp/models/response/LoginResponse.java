package com.a5thru.a5thrupaymentapp.models.response;

import java.util.List;

/**
 * Created by ankit on 24/1/19.
 */

public class LoginResponse extends Response {
    public String access_token;
    public Long expires_in;
    public String token_type;
    public String refresh_token;
    public String scope;
}
