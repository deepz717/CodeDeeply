package com.example.codedeeply.compiler;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PistonClient {
    private static final String BASE_URL = "https://emkc.org/api/v2/piston/";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit;
    }
}
