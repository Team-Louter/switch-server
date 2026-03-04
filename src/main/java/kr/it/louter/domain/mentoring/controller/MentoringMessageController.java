package kr.it.louter.domain.mentoring.controller;

import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MessageResponse;
import kr.it.louter.domain.mentoring.service.MentoringMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring/messages")
public class MentoringMessageController {
    private final MentoringMessageService mentoringMessageService;

    @PostMapping
    public MessageResponse createMessage(
            @RequestPart("request") CreateMessageRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return mentoringMessageService.createMessage(request, files);
    }

    @GetMapping
    public List<MessageResponse> getMessages() {
        return mentoringMessageService.getMessages();
    }

    @GetMapping("/{messageId}")
    public MessageResponse getMessage(@PathVariable Long messageId) {
        return mentoringMessageService.getMessage(messageId);
    }

    @PutMapping("/{messageId}")
    public MessageResponse updateMessage(
            @PathVariable Long messageId,
            @RequestBody UpdateMessageRequest request
    ) {
        return mentoringMessageService.updateMessage(messageId, request);
    }

    @DeleteMapping("/{messageId}")
    public void deleteMessage(@PathVariable Long messageId) {
        mentoringMessageService.deleteMessage(messageId);
    }
}
