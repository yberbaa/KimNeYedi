package com.example.projem1deneme;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface  EvrenApi {
    @POST("chat/completions")
    Call<EvrenResponse> sor(
            @Header("X-API-Key") String anahtar,
            @Body EvrenRequest istek);
}
