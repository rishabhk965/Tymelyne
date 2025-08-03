package com.tymelyne.dtos.institutes;

import com.tymelyne.beans.enums.SchoolType;
import com.tymelyne.dtos.institutes.EducationalInstitutionDto.AddressDto;

import lombok.Data;

@Data
public class SchoolCreationDto {
    private String name;
    private AddressDto address;
    private Integer establishedYear;
    private boolean affiliated;
    private String affiliationDetails;
    private String adminId;
    private String principalId;
    private SchoolType schoolType;
    
}
