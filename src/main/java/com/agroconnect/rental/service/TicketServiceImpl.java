package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.CreateTicketRequest;
import com.agroconnect.rental.dto.TicketResponse;
import com.agroconnect.rental.entity.DisputeTicketRecord;
import com.agroconnect.rental.entity.Rental;
import com.agroconnect.rental.exception.BadRequestException;
import com.agroconnect.rental.exception.ResourceNotFoundException;
import com.agroconnect.rental.repository.RentalRepository;
import com.agroconnect.rental.repository.TicketRepository;
import java.util.Locale;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class TicketServiceImpl implements TicketService {

    private final RentalRepository rentalRepository;
    private final TicketRepository ticketRepository;

    public TicketServiceImpl(RentalRepository rentalRepository, TicketRepository ticketRepository) {
        this.rentalRepository = rentalRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public TicketResponse createTicket(Authentication authentication, CreateTicketRequest request) {
        if (request == null) {
            throw new BadRequestException("Ticket details are required");
        }

        Rental rental = findRentalById(request.rentalId());
        assertCanAccessRental(authentication, rental);

        DisputeTicketRecord ticket = DisputeTicketRecord.create(
                trim(request.rentalId()),
                rental.getEquipmentId(),
                rental.getEquipmentName(),
                trim(request.subject()),
                trim(request.description()),
                currentUserEmail(authentication),
                authentication == null ? null : authentication.getName()
        );

        return toResponse(ticketRepository.save(ticket));
    }

    @Override
    public TicketResponse getTicket(String id, Authentication authentication) {
        DisputeTicketRecord ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        assertCanViewTicket(authentication, ticket);
        return toResponse(ticket);
    }

    private Rental findRentalById(String rentalId) {
        String trimmed = trim(rentalId);
        if (trimmed == null) {
            throw new BadRequestException("Rental id is required");
        }
        return rentalRepository.findById(trimmed)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found"));
    }

    private void assertCanAccessRental(Authentication authentication, Rental rental) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        if (Objects.equals(email, normalize(rental.getOwnerId()))
                || Objects.equals(email, normalize(rental.getFarmerId()))
                || Objects.equals(email, normalize(rental.getAgentId()))) {
            return;
        }

        throw new AccessDeniedException("You can only create tickets for your own rental");
    }

    private void assertCanViewTicket(Authentication authentication, DisputeTicketRecord ticket) {
        if (currentUserIsAdmin(authentication)) {
            return;
        }

        String email = currentUserEmail(authentication);
        if (Objects.equals(email, normalize(ticket.getCreatedById()))) {
            return;
        }

        Rental rental = findRentalById(ticket.getRentalId());
        if (Objects.equals(email, normalize(rental.getOwnerId()))
                || Objects.equals(email, normalize(rental.getFarmerId()))
                || Objects.equals(email, normalize(rental.getAgentId()))) {
            return;
        }

        throw new AccessDeniedException("You can only view your own ticket");
    }

    private boolean currentUserIsAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority));
    }

    private String currentUserEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return normalize(authentication.getName());
    }

    private TicketResponse toResponse(DisputeTicketRecord ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getRentalId(),
                ticket.getRentalEquipmentId(),
                ticket.getRentalEquipmentName(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getCreatedById(),
                ticket.getCreatedByName(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt(),
                ticket.getResolvedById(),
                ticket.getResolvedByName(),
                ticket.getResolutionNote()
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
