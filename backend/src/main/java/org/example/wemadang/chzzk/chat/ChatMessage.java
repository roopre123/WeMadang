package org.example.wemadang.chzzk.chat;

public record ChatMessage(Long streamerId,
                          String senderId,
                          String nickname,
                          boolean streamer,
                          String content,
                          long messageTime) {
}
