package com.alumni.system.service;

import com.alumni.system.dto.request.ConnectionRequestCreate;
import com.alumni.system.dto.response.ConnectionResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface ConnectionService {

    ConnectionResponse sendRequest(Long requesterUserId, ConnectionRequestCreate request);

    ConnectionResponse respondToRequest(Long connectionId, Long receiverUserId, boolean accept);

    PagedResponse<ConnectionResponse> getPendingRequestsForUser(Long userId, int page, int size);

    PagedResponse<ConnectionResponse> getMyConnections(Long userId, int page, int size);
}
