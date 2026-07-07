package com.alumni.system.repository;

import com.alumni.system.entity.Connection;
import com.alumni.system.enums.ConnectionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    /**
     * The DB enforces a UNIQUE constraint on (requester_id, receiver_id)
     * only — it does NOT prevent the reverse pair (B requesting A when A
     * already requested B). This query checks both directions so the
     * service layer can correctly reject "double" connection requests that
     * the DB constraint alone would miss.
     */
    @Query("SELECT c FROM Connection c WHERE " +
           "(c.requester.userId = :userA AND c.receiver.userId = :userB) OR " +
           "(c.requester.userId = :userB AND c.receiver.userId = :userA)")
    Optional<Connection> findBetweenUsers(@Param("userA") Long userA, @Param("userB") Long userB);

    Optional<Connection> findByConnectionIdAndReceiver_UserId(Long connectionId, Long receiverUserId);

    Page<Connection> findByReceiver_UserIdAndStatus(Long receiverUserId, ConnectionStatus status, Pageable pageable);

    @Query("SELECT c FROM Connection c WHERE c.status = 'ACCEPTED' AND " +
           "(c.requester.userId = :userId OR c.receiver.userId = :userId)")
    Page<Connection> findAcceptedConnectionsForUser(@Param("userId") Long userId, Pageable pageable);
}
