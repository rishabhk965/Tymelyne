package com.tymelyne.api;

public class ClassroomManagementApi {
    POST   /api/v1/classrooms
    GET    /api/v1/classrooms/{classroomId}
    PUT    /api/v1/classrooms/{classroomId}
    DELETE /api/v1/classrooms/{classroomId}

    GET    /api/v1/classrooms/{classroomId}/members
    POST   /api/v1/classrooms/{classroomId}/members
    DELETE /api/v1/classrooms/{classroomId}/members/{memberId}
    PUT    /api/v1/classrooms/{classroomId}/admin/{newAdminId}

    GET    /api/v1/classrooms/{classroomId}/content
    POST   /api/v1/classrooms/{classroomId}/content
    PUT    /api/v1/classrooms/{classroomId}/content/{contentId}
    DELETE /api/v1/classrooms/{classroomId}/content/{contentId}
}
