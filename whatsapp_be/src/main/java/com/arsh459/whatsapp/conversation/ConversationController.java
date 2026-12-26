package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.file.FileService;
import com.arsh459.whatsapp.security.CurrentUserId;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/conversation")
public class ConversationController {

    private final ConversationService conversationService;
    private final FileService fileService;

    public ConversationController(ConversationService conversationService, FileService fileService) {
        this.conversationService = conversationService;
        this.fileService = fileService;
    }

    @PostMapping
    public ConversationResponse open(
            @RequestBody OpenConversationRequest request,
            @CurrentUserId UUID currentUserId) {
        return conversationService.openConversation(currentUserId, request.receiverId());
    }

    @GetMapping
    public List<ConversationResponse> list(@CurrentUserId UUID currentUserId) {
        return conversationService.getConversations(currentUserId);
    }

    @PostMapping("/{conversationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable UUID conversationId, @CurrentUserId UUID currentUserId) {
        conversationService.markRead(conversationId, currentUserId);
    }

    @PostMapping("/group")
    public ConversationResponse createGroup(@RequestBody GroupRequest request, @CurrentUserId UUID currentUserId) {
        return conversationService.createGroup(currentUserId, request);
    }

    @PutMapping("/{groupId}")
    public ConversationResponse renameGroup(
            @PathVariable UUID groupId,
            @RequestBody GroupRequest request,
            @CurrentUserId UUID currentUserId) {
        return conversationService.renameGroup(groupId, currentUserId, request);
    }

    @PutMapping("/{groupId}/picture")
    public ConversationResponse changeGroupPicture(
            @PathVariable UUID groupId,
            @RequestParam MultipartFile file,
            @CurrentUserId UUID currentUserId) {
        conversationService.requireManagedGroup(groupId, currentUserId);
        return conversationService.changeGroupPicture(groupId, currentUserId, fileService.storeImage(file).url());
    }

    @PostMapping("/{groupId}/members")
    public ConversationResponse addMembers(
            @PathVariable UUID groupId,
            @RequestBody GroupRequest request,
            @CurrentUserId UUID currentUserId) {
        return conversationService.addMembers(groupId, currentUserId, request);
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
            @PathVariable UUID groupId,
            @PathVariable UUID memberId,
            @CurrentUserId UUID currentUserId) {
        conversationService.removeMember(groupId, currentUserId, memberId);
    }
}
