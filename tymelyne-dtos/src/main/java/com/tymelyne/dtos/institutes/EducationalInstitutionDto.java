package com.tymelyne.dtos.institutes;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * EducationalInstitution DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EducationalInstitutionDto {    
    private String name;
    private AddressDto address;
    private Integer establishedYear;
    private boolean affiliated;
    private String affiliationDetails;
    private String adminId;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AddressDto {
        private String street;
        private String city;
        private String state;
        private String country;
        private String zipCode;
        private List<String> references;
    }
}
