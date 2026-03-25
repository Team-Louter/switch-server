package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringMessageResponse;
import kr.it.louter.domain.mentoring.service.MentoringMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring/messages")
public class MentoringMessageController {
    private final MentoringMessageService mentoringMessageService;

    @PostMapping
    public MentoringMessageResponse createMessage(
            @RequestBody @Valid CreateMessageRequest request) {
        return mentoringMessageService.createMessage(request);
    }

    @GetMapping
    public List<MentoringMessageResponse> getMessages() {
        return mentoringMessageService.getMessages();
    }

    @GetMapping("/{messageId}")
    public MentoringMessageResponse getMessage(@PathVariable Long messageId) {
        return mentoringMessageService.getMessage(messageId);
    }

    @PutMapping("/{messageId}")
    public MentoringMessageResponse updateMessage(
            @PathVariable Long messageId,
            @RequestBody @Valid UpdateMessageRequest request
    ) {
        return mentoringMessageService.updateMessage(messageId, request);
    }

    @DeleteMapping("/{messageId}")
    public void deleteMessage(@PathVariable Long messageId) {
        mentoringMessageService.deleteMessage(messageId);
    }
}
