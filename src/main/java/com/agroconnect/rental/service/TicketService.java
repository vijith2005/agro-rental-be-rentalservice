package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.CreateTicketRequest;
import com.agroconnect.rental.dto.TicketResponse;
import org.springframework.security.core.Authentication;

public interface TicketService {
    TicketResponse createTicket(Authentication authentication, CreateTicketRequest request);
    TicketResponse getTicket(String id, Authentication authentication);
}
