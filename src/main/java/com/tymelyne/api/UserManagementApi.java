package com.tymelyne.api;

public class UserManagementApi {
    POST   /api/v1/users/register
    POST   /api/v1/users/login
    GET    /api/v1/users/{userId}
    PUT    /api/v1/users/{userId}
    GET    /api/v1/users/{userId}/timeline
    GET    /api/v1/users/search?q={query}
}
