package com.alumni.system.service.impl;

import com.alumni.system.dto.request.ConnectionRequestCreate;
import com.alumni.system.dto.response.ConnectionResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Connection;
import com.alumni.system.entity.User;
import com.alumni.system.enums.ConnectionStatus;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.ConnectionRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConnectionServiceImpl implements ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ConnectionResponse sendRequest(Long requesterUserId, ConnectionRequestCreate request) {

        if (requesterUserId.equals(request.getReceiverUserId())) {
            throw new IllegalArgumentException("You cannot send a connection request to yourself.");
        }

        User requester = userRepository.findById(requesterUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", requesterUserId));
        User receiver = userRepository.findById(request.getReceiverUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getReceiverUserId()));

        // Checks BOTH directions — see the note on ConnectionRepository.findBetweenUsers
        // for why the DB's unique constraint alone is not sufficient here.
        connectionRepository.findBetweenUsers(requesterUserId, request.getReceiverUserId())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "A connection request already exists between you and this user (status: "
                                    + existing.getStatus() + ").");
                });

        Connection connection = Connection.builder()
                .requester(requester)
                .receiver(receiver)
                .status(ConnectionStatus.PENDING)
                .message(request.getMessage())
                .build();

        Connection saved = connectionRepository.save(connection);
        log.info("Connection request sent: {} -> {}", requesterUserId, request.getReceiverUserId());

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ConnectionResponse respondToRequest(Long connectionId, Long receiverUserId, boolean accept) {
        Connection connection = connectionRepository
                .findByConnectionIdAndReceiver_UserId(connectionId, receiverUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No pending connection request found for you with this id."));

        if (connection.getStatus() != ConnectionStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This request has already been " + connection.getStatus().name().toLowerCase() + ".");
        }

        connection.setStatus(accept ? ConnectionStatus.ACCEPTED : ConnectionStatus.REJECTED);
        Connection saved = connectionRepository.save(connection);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ConnectionResponse> getPendingRequestsForUser(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var connectionPage = connectionRepository.findByReceiver_UserIdAndStatus(
                userId, ConnectionStatus.PENDING, pageable);
        return PagedResponse.from(connectionPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ConnectionResponse> getMyConnections(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var connectionPage = connectionRepository.findAcceptedConnectionsForUser(userId, pageable);
        return PagedResponse.from(connectionPage.map(this::toResponse));
    }

    // ------------------------------------------------------------------

    private ConnectionResponse toResponse(Connection connection) {
        User requester = connection.getRequester();
        User receiver = connection.getReceiver();

        return ConnectionResponse.builder()
                .connectionId(connection.getConnectionId())
                .requesterUserId(requester.getUserId())
                .requesterName(requester.getFirstName() + " " + requester.getLastName())
                .requesterRole(requester.getRole().getRoleName().name())
                .receiverUserId(receiver.getUserId())
                .receiverName(receiver.getFirstName() + " " + receiver.getLastName())
                .receiverRole(receiver.getRole().getRoleName().name())
                .status(connection.getStatus().name())
                .message(connection.getMessage())
                .createdAt(connection.getCreatedAt())
                .build();
    }
}
