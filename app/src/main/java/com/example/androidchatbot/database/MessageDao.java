package com.example.androidchatbot.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MessageDao {

    @Insert
    void insertMessage(ChatMessage message);

    @Query("SELECT * FROM messages WHERE username = :username ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getMessagesByUsername(String username);
}