package com.tymelyne.transformer.institutes;

import com.tymelyne.beans.institutes.School;
import com.tymelyne.beans.institutes.EducationalInstitution;
import com.tymelyne.dtos.institutes.SchoolDto;
import com.tymelyne.dtos.institutes.EducationalInstitutionDto;
import com.tymelyne.dtos.institutes.SchoolCreationDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between School entity and SchoolDto
 */
@Component
public class SchoolTransformer implements BaseTransformer<SchoolDto, School> {

    @Override
    public School dtoToEntity(SchoolDto dto) {
        if (dto == null) {
            return null;
        }
        
        School school = new School();
        school.setId(dto.getId());
        school.setPrincipalId(dto.getPrincipalId());
        school.setClassroomIds(dto.getClassroomIds());
        school.setSchoolMemberIds(dto.getSchoolMemberIds());
        school.setCreatorId(dto.getCreatorId());
        
        // Set inherited EducationalInstitution fields
        school.setName(dto.getName());
        school.setEstablishedYear(dto.getEstablishedYear());
        school.setAffiliated(dto.isAffiliated());
        school.setAffiliationDetails(dto.getAffiliationDetails());
        school.setAdminId(dto.getAdminId());
        
        // Transform address
        if (dto.getAddress() != null) {
            school.setAddress(addressDtoToEntity(dto.getAddress()));
        }
        
        // Set school type directly (using common enum from beans module)
        school.setSchoolType(dto.getSchoolType());
        
        return school;
    }

    @Override
    public SchoolDto entityToDto(School entity) {
        if (entity == null) {
            return null;
        }
        
        SchoolDto dto = new SchoolDto();
        dto.setId(entity.getId());
        dto.setPrincipalId(entity.getPrincipalId());
        dto.setClassroomIds(entity.getClassroomIds());
        dto.setSchoolMemberIds(entity.getSchoolMemberIds());
        dto.setCreatorId(entity.getCreatorId());
        
        // Set inherited EducationalInstitution fields
        dto.setName(entity.getName());
        dto.setEstablishedYear(entity.getEstablishedYear());
        dto.setAffiliated(entity.isAffiliated());
        dto.setAffiliationDetails(entity.getAffiliationDetails());
        dto.setAdminId(entity.getAdminId());
        
        // Transform address
        if (entity.getAddress() != null) {
            dto.setAddress(addressEntityToDto(entity.getAddress()));
        }
        
        // Set school type directly (using common enum from beans module)
        dto.setSchoolType(entity.getSchoolType());
        
        return dto;
    }
    
    /**
     * Transform SchoolDto to School entity for creation (without ID)
     * @param dto the SchoolDto
     * @return School entity ready for creation
     */
    public School getNewSchoolFromCreationRequest(String userId, SchoolCreationDto creationRequest) {
        if (creationRequest == null) {
            return null;
        }

        School school = new School();
        school.setPrincipalId(creationRequest.getPrincipalId());
        school.setCreatorId(userId);
        
        // Set inherited EducationalInstitution fields
        school.setName(creationRequest.getName());
        school.setEstablishedYear(creationRequest.getEstablishedYear());
        school.setAffiliated(creationRequest.isAffiliated());
        school.setAffiliationDetails(creationRequest.getAffiliationDetails());
        school.setAdminId(userId);
        school.setSchoolType(creationRequest.getSchoolType());
        school.setAddress(addressDtoToEntity(creationRequest.getAddress()));
        return school;
    }
    
    /**
     * Transform SchoolDto to School entity for update
     * @param dto the SchoolDto
     * @return School entity ready for update
     */
    public School dtoToEntityForUpdate(SchoolDto dto) {
        return dtoToEntity(dto);
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the School entity
     * @return SchoolDto with summary information
     */
    public SchoolDto entityToSummaryDto(School entity) {
        if (entity == null) {
            return null;
        }
        
        SchoolDto dto = new SchoolDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setPrincipalId(entity.getPrincipalId());
        dto.setCreatorId(entity.getCreatorId());
        
        dto.setSchoolType(entity.getSchoolType());
        
        // Include basic address info
        if (entity.getAddress() != null) {
            dto.setAddress(addressEntityToDto(entity.getAddress()));
        }
        
        // Exclude member and classroom IDs for summary
        
        return dto;
    }
    
    /**
     * Update entity with DTO data while preserving certain fields
     * @param entity the existing School entity
     * @param dto the SchoolDto with updates
     * @return updated School entity
     */
    public School updateEntityFromDto(School entity, SchoolDto dto) {
        if (entity == null || dto == null) {
            return entity;
        }
        
        // Update modifiable fields
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getPrincipalId() != null) {
            entity.setPrincipalId(dto.getPrincipalId());
        }
        if (dto.getEstablishedYear() != null) {
            entity.setEstablishedYear(dto.getEstablishedYear());
        }
        entity.setAffiliated(dto.isAffiliated());
        if (dto.getAffiliationDetails() != null) {
            entity.setAffiliationDetails(dto.getAffiliationDetails());
        }
        if (dto.getSchoolType() != null) {
            entity.setSchoolType(dto.getSchoolType());
        }
        if (dto.getAddress() != null) {
            entity.setAddress(addressDtoToEntity(dto.getAddress()));
        }
        if (dto.getClassroomIds() != null) {
            entity.setClassroomIds(dto.getClassroomIds());
        }
        if (dto.getSchoolMemberIds() != null) {
            entity.setSchoolMemberIds(dto.getSchoolMemberIds());
        }
        
        return entity;
    }

    /**
     * Transform address DTO to address entity
     * @param addressDto the address DTO
     * @return address entity
     */
    private EducationalInstitution.Address addressDtoToEntity(EducationalInstitutionDto.AddressDto addressDto) {
        if (addressDto == null) {
            return null;
        }

        EducationalInstitution.Address address = new EducationalInstitution.Address();
        address.setStreet(addressDto.getStreet());
        address.setCity(addressDto.getCity());
        address.setState(addressDto.getState());
        address.setCountry(addressDto.getCountry());
        address.setZipCode(addressDto.getZipCode());
        address.setReferences(addressDto.getReferences());

        return address;
    }

    /**
     * Transform address entity to address DTO
     * @param address the address entity
     * @return address DTO
     */
    private EducationalInstitutionDto.AddressDto addressEntityToDto(EducationalInstitution.Address address) {
        if (address == null) {
            return null;
        }

        EducationalInstitutionDto.AddressDto addressDto = new EducationalInstitutionDto.AddressDto();
        addressDto.setStreet(address.getStreet());
        addressDto.setCity(address.getCity());
        addressDto.setState(address.getState());
        addressDto.setCountry(address.getCountry());
        addressDto.setZipCode(address.getZipCode());
        addressDto.setReferences(address.getReferences());

        return addressDto;
    }
}
