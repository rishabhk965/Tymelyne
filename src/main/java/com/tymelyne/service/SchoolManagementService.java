package com.tymelyne.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.tymelyne.beans.User;
import com.tymelyne.beans.institutes.School;
import com.tymelyne.dtos.batches.ClassroomDto;
import com.tymelyne.dtos.institutes.SchoolCreationDto;
import com.tymelyne.dtos.institutes.SchoolDto;
import com.tymelyne.dtos.institutes.SchoolJoiningDto;
import com.tymelyne.dtos.institutes.SchoolUpdationDto;
import com.tymelyne.dtos.searchDtos.InstituteSearchCriteria;
import com.tymelyne.dtos.users.UserDto;
import com.tymelyne.repository.mysql.SchoolRepository;
import com.tymelyne.repository.mysql.UserRepository;
import com.tymelyne.transformer.institutes.SchoolTransformer;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SchoolManagementService {

    private final SchoolRepository schoolRepository;
    private final SchoolTransformer schoolTransformer;
    private final UserRepository userRepository;

    public SchoolDto createSchool(String userId, SchoolCreationDto schoolCreationDto) {
        validateSchoolCreationRequest(schoolCreationDto);
        School school = createNewSchool(userId, schoolCreationDto);
        authenticateCreatedSchool(school);
        return convertToSchoolDto(school);
    }

    public List<ClassroomDto> joinSchool(String userId, SchoolJoiningDto schoolJoiningDto) {
        Optional<User> userOptional = userRepository.findById(userId);
        Optional<School> schoolOptional = schoolRepository.findById(schoolJoiningDto.getSchoolId());
        if(userOptional.isPresent() && schoolOptional.isPresent()) {
            User user = userOptional.get();
            School school = schoolOptional.get();
            createSchoolMember(user, school);

        } else {
            throw new IllegalArgumentException("User or School not found");
        }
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
        if(schoolCreationDto.getName() == null) {
            throw new IllegalArgumentException("schoolName is null");
        }
        //TODO : Validations on School creation
    }

    private School createNewSchool(String userId, SchoolCreationDto schoolCreationDto) {
        School school = schoolTransformer.getNewSchoolFromCreationRequest(userId, schoolCreationDto);
        schoolRepository.save(school);
        return school;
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
