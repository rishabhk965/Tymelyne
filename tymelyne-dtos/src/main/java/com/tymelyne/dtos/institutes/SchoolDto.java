package com.tymelyne.dtos.institutes;

import java.util.List;

import com.tymelyne.beans.enums.SchoolType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * School DTO extending EducationalInstitution
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SchoolDto extends EducationalInstitutionDto {
    private String id;
    private SchoolType schoolType;
    private String principalId;
    private List<String> classroomIds;
    private List<String> schoolMemberIds;
    private String creatorId;
}
