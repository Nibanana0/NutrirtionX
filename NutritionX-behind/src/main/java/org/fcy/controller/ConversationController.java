package org.fcy.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.ChatConversation;
import org.fcy.domain.po.Result;
import org.fcy.service.IChatConversationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.fcy.domain.po.Result.success;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final IChatConversationService service;
    /**
     * 获取会话列表
     */
    @GetMapping
    public Result<List<ChatConversation>> list() {
        return success(service.listByCurrentUser());
    }
    /**
     * 获取会话详情
     */
    @GetMapping("/{id}")
    public Result<ChatConversation> get(@PathVariable Long id) {
        return success(service.getByIdForCurrentUser(id));
    }
    /**
     * 保存会话
     */
    @PostMapping
    public Result<String> save(@RequestBody SaveReq req) {
        service.saveOrUpdateByMemoryId(req.getMemoryId(), req.getTitle(), req.getMessagesJson());
        return success("ok");
    }
    /**
     * 删除会话
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        service.deleteByIdForCurrentUser(id);
        return success("ok");
    }
    /**
     * 清空会话
     */
    @DeleteMapping
    public Result<String> clear() {
        service.clearForCurrentUser();
        return success("ok");
    }
    /**
     * 请求参数
     */
    @Data
    public static class SaveReq {
        private String memoryId;
        private String title;
        private String messagesJson;
    }
}







