package com.example.androidchatbot.repositories;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.example.androidchatbot.api.GeminiApiService;
import com.example.androidchatbot.api.RetrofitClient;
import com.example.androidchatbot.database.AppDatabase;
import com.example.androidchatbot.database.ChatMessage;
import com.example.androidchatbot.database.MessageDao;
import com.example.androidchatbot.models.GeminiRequest;
import com.example.androidchatbot.models.GeminiResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatRepository {
    private MessageDao messageDao;
    private GeminiApiService apiService;
    private String apiKey;

    public ChatRepository(Context context, String apiKey) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.messageDao = database.messageDao();
        this.apiService = RetrofitClient.getApiService();
        this.apiKey = apiKey;
    }

    public LiveData<List<ChatMessage>> getMessages(String username) {
        return messageDao.getMessagesByUsername(username);
    }

    public void insertMessage(ChatMessage message) {
        new Thread(() -> messageDao.insertMessage(message)).start();
    }

    public void sendMessageToGemini(String userMessage, String username, GeminiCallback callback) {
        GeminiRequest.Part part = new GeminiRequest.Part(userMessage);
        List<GeminiRequest.Part> parts = new ArrayList<>();
        parts.add(part);

        GeminiRequest.Content content = new GeminiRequest.Content(parts);
        List<GeminiRequest.Content> contents = new ArrayList<>();
        contents.add(content);

        GeminiRequest request = new GeminiRequest(contents);

        Call<GeminiResponse> call = apiService.generateContent(request, apiKey);
        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                Log.d("GeminiAPI", "Response Code: " + response.code());
                Log.d("GeminiAPI", "Response Message: " + response.message());

                if (response.isSuccessful() && response.body() != null) {
                    try {
                        List<GeminiResponse.Candidate> candidates = response.body().getCandidates();
                        if (candidates != null && !candidates.isEmpty()) {
                            String botResponse = candidates.get(0).getContent()
                                    .getParts().get(0).getText();
                            callback.onSuccess(botResponse);
                        }
                    } catch (Exception e) {
                        Log.e("GeminiAPI", "Error parsing response", e);
                        callback.onError("Error parsing response");
                    }
                } else {
                    Log.e("GeminiAPI", "API returned error: " + response.code());
                    callback.onError("API Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                Log.e("GeminiAPI", "Network Error", t);
                callback.onError("Network Error");
            }
        });
    }

    public interface GeminiCallback {
        void onSuccess(String response);
        void onError(String error);
    }
}