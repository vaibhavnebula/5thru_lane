package com.a5thru.a5thrupaymentapp.services;

import android.text.TextUtils;

import com.a5thru.a5thrupaymentapp.adapters.BooleanTypeAdapter;
import com.a5thru.a5thrupaymentapp.models.AuthenticationListener;
import com.a5thru.a5thrupaymentapp.models.Camera;
import com.a5thru.a5thrupaymentapp.models.Customer;
import com.a5thru.a5thrupaymentapp.models.Lane;
import com.a5thru.a5thrupaymentapp.models.Outlet;
import com.a5thru.a5thrupaymentapp.models.RequestListener;
import com.a5thru.a5thrupaymentapp.models.Terminal.Terminal;
import com.a5thru.a5thrupaymentapp.models.Terminal.TerminalCamera;
import com.a5thru.a5thrupaymentapp.models.request.LoginRequest;
import com.a5thru.a5thrupaymentapp.models.request.SaveCardRequest;
import com.a5thru.a5thrupaymentapp.models.response.GetResponse;
import com.a5thru.a5thrupaymentapp.models.response.LoginResponse;
import com.a5thru.a5thrupaymentapp.utilities.AppManager;
import com.a5thru.a5thrupaymentapp.utilities.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.HeaderMap;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.QueryMap;

/**
 * Created by ankit on 24/1/19.
 */

public class HTTPService {
    private static final HTTPService ourInstance = new HTTPService();

    public static HTTPService getInstance() {
        return ourInstance;
    }

    private HTTPService() {
    }

    private interface ApiEndpoint {

        @FormUrlEncoded
        @POST("/connect/token")
        public Call<LoginResponse> login(@HeaderMap Map<String, String> headers,
                                         @Field("client_id") String client_id,
                                         @Field("client_secret") String client_secret,
                                         @Field("grant_type") String grant_type,
                                         @Field("username") String username,
                                         @Field("password") String password
                                         );

        @GET("api/app/location")
        public Call<GetResponse<Outlet>> getOutlets(@HeaderMap Map<String, String> headers);

        @GET("api/app/location/{outletId}/terminal")
        public Call<ArrayList<Terminal>> getTerminals(@HeaderMap Map<String, String> headers, @Path("outletId") String outletId);

        @GET("api/app/location/{outletId}/metrics")
        public Call<JsonObject> getMetrics(@HeaderMap Map<String, String> headers, @Path("outletId") String outletId);

        @GET("api/app/location/{outletId}/camera-lanes?includes=rtsp")
        public Call<GetResponse<Lane>> getLanes(@HeaderMap Map<String, String> headers, @Path("outletId") String outletId);

        @GET("api/outlet/{outletId}/camera/terminal/association")
        public Call<ArrayList<TerminalCamera>> getCameraTerminalAssociation(@HeaderMap Map<String, String> headers, @Path("outletId") String outletId);

        @POST("api/customer/{customerid}/creditcard")
        public Call<JsonObject> saveCardData(@HeaderMap Map<String, String> headers, @Body SaveCardRequest body, @Path("customerid") String customerid);

        @PUT("api/customer/{customerid}")
        public Call<JsonObject> updateCustomer(@HeaderMap Map<String, String> headers, @Body Customer body, @Path("customerid") String customerid);


        @FormUrlEncoded
        @POST("/connect/token")
        public Call<LoginResponse> refreshToken(@HeaderMap Map<String, String> headers,
                                                @Field("grant_type") String grantType,
                                                @Field("refresh_token") String refresh_token,
                                                @Field("client_id") String client_id,
                                                @Field("client_secret") String client_secret);
    }

    private static OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

    private static Gson gson = new GsonBuilder()
            .setLenient()
            .create();

    public <S> S createWebService(Class<S> serviceClass) {

        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.level(HttpLoggingInterceptor.Level.BODY);
        httpClient.addInterceptor(interceptor).build();

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(Boolean.class, new BooleanTypeAdapter());
        final Gson responseGson = gsonBuilder.create();

        Retrofit.Builder builder = new Retrofit.Builder()
//                .baseUrl("http://5thru-merchant-backend.us-west-2.elasticbeanstalk.com/")
//                .baseUrl("https://merchant5thru-dev.herokuapp.com/")
                .baseUrl(Constants.SERVER_URL)
                .addConverterFactory(GsonConverterFactory.create(responseGson));
        Retrofit retrofit = builder.client(httpClient.readTimeout(60, TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS).build()).build();
        return retrofit.create(serviceClass);
    }

    protected Map<String, String> createHeaders()
    {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");

        return headers;
    }

    public void login(String username, String password, final AuthenticationListener<LoginResponse> listener) {
        LoginRequest loginRequest = new LoginRequest(username, password);

        Call<LoginResponse> request = createWebService(ApiEndpoint.class).login(createHeaders(), Constants.CLIENT, Constants.CLIENT_SECRET, "password", username, password);

        request.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful()) {
                    listener.onAuthenticationComplete(response.body());
                }
                else
                    listener.onAuthenticationFailed(response.message());
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                if (t != null)
                    listener.onAuthenticationFailed(t.getLocalizedMessage());
                else
                    listener.onAuthenticationFailed("General Network Error");
            }
        });
    }

    public void getOutlets(final RequestListener<GetResponse<Outlet>> listener) {
        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);

        Call<GetResponse<Outlet>> request = createWebService(ApiEndpoint.class).getOutlets(headers);

        request.enqueue(new Callback<GetResponse<Outlet>>() {
            @Override
            public void onResponse(Call<GetResponse<Outlet>> call, Response<GetResponse<Outlet>> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(response.body());
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<GetResponse<Outlet>> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void getCameraTerminalAssociation(String outletId, final RequestListener<ArrayList<TerminalCamera>> listener) {
        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);

        Call<ArrayList<TerminalCamera>> request = createWebService(ApiEndpoint.class).getCameraTerminalAssociation(headers, outletId);

        request.enqueue(new Callback<ArrayList<TerminalCamera>>() {
            @Override
            public void onResponse(Call<ArrayList<TerminalCamera>> call, Response<ArrayList<TerminalCamera>> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(response.body());
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<ArrayList<TerminalCamera>> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void getLanes(String outletId, final RequestListener<GetResponse<Lane>> listener) {
        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);

        Call<GetResponse<Lane>> request = createWebService(ApiEndpoint.class).getLanes(headers, outletId);

        request.enqueue(new Callback<GetResponse<Lane>>() {
            @Override
            public void onResponse(Call<GetResponse<Lane>> call, Response<GetResponse<Lane>> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(response.body());
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<GetResponse<Lane>> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void getTerminals(String outletId, final RequestListener<ArrayList<Terminal>> listener) {
        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);

        Call<ArrayList<Terminal>> request = createWebService(ApiEndpoint.class).getTerminals(headers, outletId);

        request.enqueue(new Callback<ArrayList<Terminal>>() {
            @Override
            public void onResponse(Call<ArrayList<Terminal>> call, Response<ArrayList<Terminal>> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(response.body());
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<ArrayList<Terminal>> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void getMetrics(String outletId, final RequestListener<JsonObject> listener) {
        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);

        Call<JsonObject> request = createWebService(ApiEndpoint.class).getMetrics(headers, outletId);

        request.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(response.body());
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void saveCardTrackData(String maskedPAN, String customerid, String expiryMonth, String expiryYear, String name, final RequestListener<Boolean> listener) {
        SaveCardRequest saveCardRequest = new SaveCardRequest();
        saveCardRequest.setCardholderName(name);
        saveCardRequest.setExpiryMonth(expiryMonth);
        saveCardRequest.setExpiryYear(expiryYear);
        saveCardRequest.setCardNumber(maskedPAN);

        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);


        Call<JsonObject> request = createWebService(ApiEndpoint.class).saveCardData(headers, saveCardRequest, customerid);

        request.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(true);
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void updateCustomerPhoneNumber(String phoneNumber, String customerid, final RequestListener<Boolean> listener) {
        Customer customer = new Customer();
        customer.phone = phoneNumber;

        Map<String, String> headers = createHeaders();
        String token = AppManager.getSharedPreference("Token", String.class, "");
        headers.put("Authorization", "Bearer " + token);


        Call<JsonObject> request = createWebService(ApiEndpoint.class).updateCustomer(headers, customer, customerid);

        request.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful()) {

                    listener.onRequestComplete(true);
                }
                else
                    listener.onRequestFailed(response.message());
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (t != null)
                    listener.onRequestFailed(t.getLocalizedMessage());
                else
                    listener.onRequestFailed("General Network Error");
            }
        });
    }

    public void refreshToken(String refreshToken, final AuthenticationListener<LoginResponse> listener) {
//        LoginRequest loginRequest = new LoginRequest(username, password);

        Call<LoginResponse> request = createWebService(ApiEndpoint.class).refreshToken(createHeaders(), "refresh_token", refreshToken, Constants.CLIENT, Constants.CLIENT_SECRET);

        request.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful()) {
                    listener.onAuthenticationComplete(response.body());
                }
                else
                    listener.onAuthenticationFailed(response.message());
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                if (t != null)
                    listener.onAuthenticationFailed(t.getLocalizedMessage());
                else
                    listener.onAuthenticationFailed("General Network Error");
            }
        });
    }
}
