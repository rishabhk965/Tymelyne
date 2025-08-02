package com.tymelyne.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.tymelyne.beans.institutes.School;
import com.tymelyne.dtos.UserDto;
import com.tymelyne.dtos.batches.ClassroomDto;
import com.tymelyne.dtos.institutes.SchoolCreationDto;
import com.tymelyne.dtos.institutes.SchoolDto;
import com.tymelyne.dtos.institutes.SchoolUpdationDto;
import com.tymelyne.dtos.searchDtos.InstituteSearchCriteria;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SchoolManagementService {

    public SchoolDto createSchool(SchoolCreationDto schoolCreationDto) {
        validateSchoolCreationRequest(schoolCreationDto);
        School school = createNewSchool(schoolCreationDto);
        authenticateCreatedSchool(school);
        SchoolDto schoolDto = convertToSchoolDto(school);
        return schoolDto;
    }

    public List<ClassroomDto> joinSchool(String schoolId, UserDto user) {
        //TODO : Join School
        return new ArrayList<>();
    }

    public boolean assignPrincipal(String schoolId, UUID principalId) {
        return false;
    }

    public List<ClassroomDto> getSchoolClassrooms(String schoolId) {
        return new ArrayList<>();
    }


    public List<SchoolDto> searchSchools(InstituteSearchCriteria criteria) {
        return new ArrayList<>();
    }

    public SchoolDto updateSchoolInfo(String schoolId, SchoolUpdationDto schoolUpdationRequest) {
        validateSchoolUpdationRequest(schoolUpdationRequest);
        School school = updateSchool(schoolId, schoolUpdationRequest);
        SchoolDto schoolDto = convertToSchoolDto(school);
        return schoolDto;
    }

    private void validateSchoolCreationRequest(SchoolCreationDto schoolCreationDto) {
        if (schoolCreationDto == null) {
            throw new IllegalArgumentException("schoolCreationDto is null");
        }
        //TODO : Validations on School creation
    }

    private School createNewSchool(SchoolCreationDto schoolCreationDto) {
        //TODO : Create new School
        return new School();
    }

    private void authenticateCreatedSchool(School school) {
        //TODO : Authenticate created School
    }

    private SchoolDto convertToSchoolDto(School school) {
        //TODO : Convert School to SchoolDto
        return new SchoolDto();
    }

    private void validateSchoolUpdationRequest(SchoolUpdationDto schoolUpdationRequest) {
        if (schoolUpdationRequest == null) {
            throw new IllegalArgumentException("schoolUpdationRequest is null");
        }
        //TODO : Validations on School updation
    }

    private School updateSchool(String schoolId, SchoolUpdationDto schoolUpdationRequest) {
        //TODO : Update School
        return new School();
    }

}
