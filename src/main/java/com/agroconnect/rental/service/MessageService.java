package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.MessageRequest;
import com.agroconnect.rental.dto.MessageResponse;
import java.util.List;
import org.springframework.security.core.Authentication;

public interface MessageService {
    MessageResponse sendMessage(Authentication authentication, MessageRequest request);
    List<MessageResponse> getThread(String rentalId, Authentication authentication);
}
