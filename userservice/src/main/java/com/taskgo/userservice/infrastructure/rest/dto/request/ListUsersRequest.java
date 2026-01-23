package com.taskgo.userservice.infrastructure.rest.dto.request;

import java.util.List;

public record ListUsersRequest(
    String email,
    String status,
    List<String> roles,
    Integer page,
    Integer size,
    String sortBy,
    String sortDirection
) {
    public ListUsersRequest {
        page = page != null ? page : 0;
        size = size != null ? size : 20;
        sortBy = sortBy != null ? sortBy : "createdAt";
        sortDirection = sortDirection != null ? sortDirection : "desc";
    }
}