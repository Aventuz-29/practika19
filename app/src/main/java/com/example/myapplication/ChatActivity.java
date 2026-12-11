package com.example.myapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView messagesRecyclerView;
    private EditText messageInput;
    private Button sendButton;

    private final List<Message> messageList = new ArrayList<>();
    private MessageAdapter adapter;
    private DatabaseReference messagesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);

        String myId = UserStaticInfo.profileId != null ? UserStaticInfo.profileId : "1";

        adapter = new MessageAdapter(messageList, myId, this::showMessageOptionsDialog);
        messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messagesRecyclerView.setAdapter(adapter);

        // Общий узел сообщений в Firebase
        messagesRef = FirebaseDatabase.getInstance().getReference(UserStaticInfo.MESSAGES);

        sendButton.setOnClickListener(v -> sendMessage(myId));
        listenMessages();
    }

    private void sendMessage(String senderId) {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String msgId = messagesRef.push().getKey();
        if (msgId == null) return;

        Message msg = new Message(msgId, senderId, text, System.currentTimeMillis());
        messagesRef.child(msgId).setValue(msg);
        messageInput.setText("");
    }

    private void listenMessages() {
        messagesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Message msg = child.getValue(Message.class);
                    if (msg != null) {
                        if (msg.id == null) msg.id = child.getKey();
                        messageList.add(msg);
                    }
                }
                adapter.notifyDataSetChanged();
                if (!messageList.isEmpty()) {
                    messagesRecyclerView.scrollToPosition(messageList.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this, "Ошибка загрузки сообщений", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showMessageOptionsDialog(Message message) {
        String[] options = {"Изменить", "Удалить"};
        new AlertDialog.Builder(this)
                .setTitle("Действие с сообщением")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(message);
                    } else if (which == 1) {
                        deleteMessage(message);
                    }
                })
                .show();
    }

    private void showEditDialog(Message message) {
        EditText editInput = new EditText(this);
        editInput.setText(message.text);
        editInput.setSelection(message.text != null ? message.text.length() : 0);

        new AlertDialog.Builder(this)
                .setTitle("Изменить сообщение")
                .setView(editInput)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String newText = editInput.getText().toString().trim();
                    if (!newText.isEmpty() && message.id != null) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("text", newText);
                        updates.put("isEdited", true);
                        messagesRef.child(message.id).updateChildren(updates);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteMessage(Message message) {
        if (message.id == null) return;
        Map<String, Object> updates = new HashMap<>();
        updates.put("isDeleted", true);
        updates.put("text", "");
        messagesRef.child(message.id).updateChildren(updates);
    }
}