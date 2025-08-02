package com.tymelyne.dtos.institutes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * University DTO extending EducationalInstitution
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UniversityDto extends EducationalInstitutionDto {
    // Currently inherits all fields from EducationalInstitutionDto
    // Add additional fields specific to University as needed
}
