package com.tymelyne.dtos.searchDtos;

import lombok.Data;

@Data
public class InstituteSearchCriteria {
    private String name;
    private String city;
    private String state;
    private String country;
    private String zipCode;
}
