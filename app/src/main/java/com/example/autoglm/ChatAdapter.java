package com.example.autoglm;

import android.text.Selection;
import android.text.Spannable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * 聊天消息适配器
 */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ChatMessage> messages = new ArrayList<>();

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void clear() {
        messages.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == ChatMessage.TYPE_USER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_user, parent, false);
            return new UserMessageHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_message_assistant, parent, false);
            return new AssistantMessageHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        if (holder instanceof UserMessageHolder) {
            ((UserMessageHolder) holder).bind(message);
        } else if (holder instanceof AssistantMessageHolder) {
            ((AssistantMessageHolder) holder).bind(message);
        }
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewAttachedToWindow(holder);
        // 确保 TextView 可选择
        TextView tv = null;
        if (holder instanceof AssistantMessageHolder) {
            tv = ((AssistantMessageHolder) holder).textContent;
        } else if (holder instanceof UserMessageHolder) {
            tv = ((UserMessageHolder) holder).textContent;
        }
        if (tv != null) {
            tv.setEnabled(true);
            tv.setFocusable(true);
            tv.setFocusableInTouchMode(true);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // 用户消息 ViewHolder（靠右）
    static class UserMessageHolder extends RecyclerView.ViewHolder {
        TextView textContent;

        UserMessageHolder(View itemView) {
            super(itemView);
            textContent = itemView.findViewById(R.id.text_content);
        }

        void bind(ChatMessage message) {
            textContent.setText(message.getContent());
        }
    }

    // 助手消息 ViewHolder（靠左）
    static class AssistantMessageHolder extends RecyclerView.ViewHolder {
        TextView textContent;

        AssistantMessageHolder(View itemView) {
            super(itemView);
            textContent = itemView.findViewById(R.id.text_content);
        }

        void bind(ChatMessage message) {
            textContent.setText(message.getContent());
        }
    }
}
