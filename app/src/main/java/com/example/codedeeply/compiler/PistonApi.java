package com.example.codedeeply.compiler;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import java.util.Map;

public interface PistonApi {
    @POST("execute")
    Call<Map<String, Object>> executeCode(@Body Map<String, Object> body);
}
