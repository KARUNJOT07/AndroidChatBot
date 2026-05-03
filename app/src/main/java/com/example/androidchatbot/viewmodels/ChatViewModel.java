package com.example.androidchatbot.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.androidchatbot.R;
import com.example.androidchatbot.database.ChatMessage;
import com.example.androidchatbot.repositories.ChatRepository;
import java.util.List;

public class ChatViewModel extends AndroidViewModel {
    private ChatRepository repository;
    private LiveData<List<ChatMessage>> messages;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public ChatViewModel(Application application) {
        super(application);
        String apiKey = application.getString(R.string.gemini_api_key);
        repository = new ChatRepository(application.getApplicationContext(), apiKey);
        isLoading.setValue(false);
    }

    public void setUsername(String username) {
        messages = repository.getMessages(username);
    }

    public LiveData<List<ChatMessage>> getMessages() {
        return messages;
    }

    public MutableLiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void sendMessage(String userMessage, String username) {
        ChatMessage chatMessage = new ChatMessage(userMessage, true, System.currentTimeMillis(), username);
        repository.insertMessage(chatMessage);

        isLoading.setValue(true);
        repository.sendMessageToGemini(userMessage, username, new ChatRepository.GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                ChatMessage botMessage = new ChatMessage(response, false, System.currentTimeMillis(), username);
                repository.insertMessage(botMessage);
                isLoading.setValue(false);
            }

            @Override
            public void onError(String error) {
                ChatMessage errorMessage = new ChatMessage("Error: " + error, false, System.currentTimeMillis(), username);
                repository.insertMessage(errorMessage);
                isLoading.setValue(false);
            }
        });
    }
}