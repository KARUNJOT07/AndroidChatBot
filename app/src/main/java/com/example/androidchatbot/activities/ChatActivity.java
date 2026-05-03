package com.example.androidchatbot.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.androidchatbot.R;
import com.example.androidchatbot.adapters.MessageAdapter;
import com.example.androidchatbot.viewmodels.ChatViewModel;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView messagesRecyclerView;
    private EditText messageInput;
    private Button sendButton;
    private ProgressBar loadingIndicator;
    private MessageAdapter messageAdapter;
    private ChatViewModel chatViewModel;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        username = getIntent().getStringExtra("username");
        if (username == null) {
            username = "User";
        }

        String apiKey = getString(R.string.gemini_api_key);
        if (apiKey.equals("YOUR_API_KEY_HERE")) {
            Toast.makeText(this, "Error: Add your API key to strings.xml", Toast.LENGTH_LONG).show();
        }

        messagesRecyclerView = findViewById(R.id.messages_recycler_view);
        messageInput = findViewById(R.id.message_input);
        sendButton = findViewById(R.id.send_button);
        loadingIndicator = findViewById(R.id.loading_indicator);

        messageAdapter = new MessageAdapter();
        messagesRecyclerView.setAdapter(messageAdapter);
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        chatViewModel = new ViewModelProvider.AndroidViewModelFactory(getApplication())
                .create(ChatViewModel.class);
        chatViewModel.setUsername(username);

        chatViewModel.getMessages().observe(this, messages -> {
            messageAdapter.setMessages(messages);
            if (messages.size() > 0) {
                messagesRecyclerView.scrollToPosition(messages.size() - 1);
            }
        });

        chatViewModel.getIsLoading().observe(this, isLoading -> {
            loadingIndicator.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
        });

        sendButton.setOnClickListener(v -> {
            String message = messageInput.getText().toString().trim();
            if (!message.isEmpty()) {
                chatViewModel.sendMessage(message, username);
                messageInput.setText("");
            }
        });

        setTitle("Chat - " + username);
    }
}