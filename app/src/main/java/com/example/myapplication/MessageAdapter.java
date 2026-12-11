package com.example.myapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    public interface OnMessageLongClickListener {
        void onMessageLongClick(Message message);
    }

    private final List<Message> messages;
    private final String currentUserId;
    private final OnMessageLongClickListener longClickListener;

    public MessageAdapter(List<Message> messages, String currentUserId, OnMessageLongClickListener longClickListener) {
        this.messages = messages;
        this.currentUserId = currentUserId;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message msg = messages.get(position);
        boolean isMine = msg.senderId != null && msg.senderId.equals(currentUserId);

        // Свои сообщения — справа, чужие — слева
        holder.messageContainer.setGravity(isMine ? Gravity.END : Gravity.START);

        if (msg.isDeleted) {
            holder.messageText.setText("Сообщение удалено");
            holder.messageText.setTypeface(null, Typeface.ITALIC);
            holder.messageText.setTextColor(Color.GRAY);
            holder.messageStatus.setVisibility(View.GONE);
        } else {
            holder.messageText.setText(msg.text);
            holder.messageText.setTypeface(null, Typeface.NORMAL);
            holder.messageText.setTextColor(Color.BLACK);

            if (msg.isEdited) {
                holder.messageStatus.setText("изменено");
                holder.messageStatus.setVisibility(View.VISIBLE);
            } else {
                holder.messageStatus.setVisibility(View.GONE);
            }
        }

        // Long click только для своих неудалённых сообщений
        holder.itemView.setOnLongClickListener(v -> {
            if (isMine && !msg.isDeleted && longClickListener != null) {
                longClickListener.onMessageLongClick(msg);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout messageContainer;
        TextView messageText;
        TextView messageStatus;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageContainer = itemView.findViewById(R.id.messageContainer);
            messageText = itemView.findViewById(R.id.messageText);
            messageStatus = itemView.findViewById(R.id.messageStatus);
        }
    }
}