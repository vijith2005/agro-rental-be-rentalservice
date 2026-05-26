package com.agroconnect.rental.controller;

import com.agroconnect.rental.dto.CreateTicketRequest;
import com.agroconnect.rental.dto.TicketResponse;
import com.agroconnect.rental.service.TicketService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping({"", "/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TicketResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateTicketRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.createTicket(authentication, request));
    }

    @GetMapping({"/{id}", "/{id}/"})
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TicketResponse> getById(
            @PathVariable String id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ticketService.getTicket(id, authentication));
    }
}
