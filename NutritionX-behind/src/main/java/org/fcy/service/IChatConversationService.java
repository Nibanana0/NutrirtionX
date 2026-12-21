package org.fcy.service;

import org.fcy.domain.po.ChatConversation;

import java.util.List;

public interface IChatConversationService {
    List<ChatConversation> listByCurrentUser();
    ChatConversation getByIdForCurrentUser(Long id);
    void saveOrUpdateByMemoryId(String memoryId, String title, String messagesJson);
    void deleteByIdForCurrentUser(Long id);
    void clearForCurrentUser();
}







