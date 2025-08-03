package com.tymelyne.service;

import java.util.ArrayList;
import java.util.List;

import com.tymelyne.beans.batches.Classroom;
import com.tymelyne.dtos.batches.ClassroomCreationDto;
import com.tymelyne.dtos.batches.ClassroomDto;
import com.tymelyne.dtos.batches.ClassroomUpdationDto;
import com.tymelyne.dtos.members.ClassroomMemberDto;
import com.tymelyne.dtos.searchDtos.ClassroomSearchCriteria;
import com.tymelyne.dtos.users.UserDto;

public class ClassroomManagementService {

    public ClassroomDto createClassroom(ClassroomCreationDto classroomCreationDto) {
        validateClassroomCreationRequest(classroomCreationDto);
        Classroom classroom = createNewClassroom(classroomCreationDto);
        ClassroomDto classroomDto = convertToClassroomDto(classroom);
        return classroomDto;
    }

    public List<ClassroomMemberDto> joinClassroom(String classroomId, UserDto user) {
        //TODO : Join Classroom
        return new ArrayList<>();
    }

    public List<ClassroomMemberDto> getClassroomMembers(String classroomId) {
        return new ArrayList<>();
    }


    public List<ClassroomDto> searchClassrooms(ClassroomSearchCriteria criteria) {
        return new ArrayList<>();
    }

    public ClassroomDto updateClassroomInfo(String classroomId, ClassroomUpdationDto classroomUpdationRequest) {
        validateClassroomUpdationRequest(classroomUpdationRequest);
        Classroom classroom = updateClassroom(classroomId, classroomUpdationRequest);
        ClassroomDto classroomDto = convertToClassroomDto(classroom);
        return classroomDto;
    }

    private void validateClassroomCreationRequest(ClassroomCreationDto classroomCreationDto) {
        if (classroomCreationDto == null) {
            throw new IllegalArgumentException("classroomCreationDto is null");
        }
        //TODO : Validations on Classroom creation
    }

    private Classroom createNewClassroom(ClassroomCreationDto classroomCreationDto) {
        //TODO : Create new Classroom
        return new Classroom();
    }

    private ClassroomDto convertToClassroomDto(Classroom classroom) {
        //TODO : Convert Classroom to ClassroomDto
        return new ClassroomDto();
    }

    private void validateClassroomUpdationRequest(ClassroomUpdationDto classroomUpdationRequest) {
        if (classroomUpdationRequest == null) {
            throw new IllegalArgumentException("classroomUpdationRequest is null");
        }
        //TODO : Validations on Classroom updation
    }

    private Classroom updateClassroom(String classroomId, ClassroomUpdationDto classroomUpdationRequest) {
        //TODO : Update Classroom
        return new Classroom();
    }

}


    // public Classroom createClassroom(UUID creatorId, UUID classroomId, ClassroomData data);
    // public ClassroomMember joinClassroom(UUID userId, UUID classroomId, String inviteCode);
    // public Invitation inviteToClassroom(UUID classroomId, String email, ClassroomRole role);
    // public boolean transferAdmin(UUID classroomId, UUID currentAdminId, UUID newAdminId);
    // public List<ClassroomMember> getClassroomMembers(UUID classroomId);
    // public ClassroomContent postContent(UUID classroomId, UUID authorId, ContentData content);
    // public void removeClassroomMember(UUID classroomId, UUID memberId);
    // public List<Classroom> getUserClassrooms(UUID userId);
