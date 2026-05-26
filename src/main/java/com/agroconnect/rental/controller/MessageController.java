package com.agroconnect.rental.controller;

import com.agroconnect.rental.dto.MessageRequest;
import com.agroconnect.rental.dto.MessageResponse;
import com.agroconnect.rental.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping({"", "/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MessageResponse> send(
            Authentication authentication,
            @Valid @RequestBody MessageRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messageService.sendMessage(authentication, request));
    }

    @GetMapping({"/rental/{rentalId}", "/rental/{rentalId}/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MessageResponse>> thread(
            @PathVariable String rentalId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(messageService.getThread(rentalId, authentication));
    }
}
