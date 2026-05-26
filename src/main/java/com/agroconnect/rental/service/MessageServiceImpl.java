package com.agroconnect.rental.service;

import com.agroconnect.rental.dto.MessageRequest;
import com.agroconnect.rental.dto.MessageResponse;
import com.agroconnect.rental.entity.Rental;
import com.agroconnect.rental.entity.RentalMessageEntry;
import com.agroconnect.rental.entity.RentalStatus;
import com.agroconnect.rental.exception.BadRequestException;
import com.agroconnect.rental.exception.ResourceNotFoundException;
import com.agroconnect.rental.repository.RentalMessageRepository;
import com.agroconnect.rental.repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class MessageServiceImpl implements MessageService {

    private final RentalRepository rentalRepository;
    private final RentalMessageRepository messageRepository;

    public MessageServiceImpl(RentalRepository rentalRepository, RentalMessageRepository messageRepository) {
        this.rentalRepository = rentalRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    public MessageResponse sendMessage(Authentication authentication, MessageRequest request) {
        if (request == null) {
            throw new BadRequestException("Message details are required");
        }

        Rental rental = findRentalById(request.rentalId());
        assertCanAccessRental(authentication, rental);

        RentalMessageEntry message = RentalMessageEntry.create(
                trim(request.rentalId()),
                currentUserEmail(authentication),
                authentication == null ? null : authentication.getName(),
                currentUserRole(authentication),
                trim(request.text())
        );

        messageRepository.save(message);
        rental.setUpdatedAt(LocalDateTime.now());
        rentalRepository.save(rental);

        return toResponse(message);
    }

    @Override
    public List<MessageResponse> getThread(String rentalId, Authentication authentication) {
        Rental rental = findRentalById(rentalId);
        assertCanAccessRental(authentication, rental);
        return messageRepository.findByRentalIdIgnoreCaseOrderByCreatedAtAsc(normalize(rentalId))
                .stream()
                .map(this::toResponse)
                .toList();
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

        throw new AccessDeniedException("You can only access your own rental conversation");
    }

    private boolean currentUserIsAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority));
    }

    private String currentUserRole(Authentication authentication) {
        if (authentication == null) {
            return "";
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority != null && authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElse("");
    }

    private String currentUserEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return normalize(authentication.getName());
    }

    private MessageResponse toResponse(RentalMessageEntry message) {
        return new MessageResponse(
                message.getId(),
                message.getRentalId(),
                message.getSenderId(),
                message.getSenderName(),
                message.getSenderRole(),
                message.getText(),
                message.getCreatedAt()
        );
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
