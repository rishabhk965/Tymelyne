package com.tymelyne.api;

public class InvitationManagementApi {
    POST   /api/v1/invitations
    GET    /api/v1/invitations/{invitationId}
    PUT    /api/v1/invitations/{invitationId}/accept
    PUT    /api/v1/invitations/{invitationId}/decline
    GET    /api/v1/users/{userId}/invitations
}
