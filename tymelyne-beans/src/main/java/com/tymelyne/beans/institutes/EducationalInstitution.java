package com.tymelyne.beans.institutes;

import java.util.List;

import lombok.Data;

@Data
public abstract class EducationalInstitution {    
    private String name;
    private Address address;
    private Integer establishedYear;
    private boolean affiliated;
    private String affiliationDetails;
    private String adminId;

    @Data
    public static class Address {
        private String street;
        private String city;
        private String state;
        private String country;
        private String zipCode;
        private List<String> references;
    }
}
