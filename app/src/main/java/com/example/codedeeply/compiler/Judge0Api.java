package com.example.codedeeply.compiler;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface Judge0Api {
    @POST("submissions?base64_encoded=false&wait=true")
    Call<Map<String, Object>> executeCode(@Body Map<String, Object> body);
}