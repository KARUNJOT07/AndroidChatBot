package com.example.androidchatbot.api;

import com.example.androidchatbot.models.GeminiRequest;
import com.example.androidchatbot.models.GeminiResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;
import com.example.androidchatbot.models.GeminiRequest;
public interface GeminiApiService {

    @POST("v1beta/models/gemini-pro:generateContent")
    Call<GeminiResponse> generateContent(
            @Body GeminiRequest request,
            @Query("key") String apiKey
    );
}