package com.tymelyne.transformer.institutes;

import com.tymelyne.beans.institutes.University;
import com.tymelyne.beans.institutes.EducationalInstitution;
import com.tymelyne.dtos.institutes.UniversityDto;
import com.tymelyne.dtos.institutes.EducationalInstitutionDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between University entity and UniversityDto
 */
@Component
public class UniversityTransformer implements BaseTransformer<UniversityDto, University> {

    @Override
    public University dtoToEntity(UniversityDto dto) {
        if (dto == null) {
            return null;
        }
        
        University university = new University();
        
        // Set inherited EducationalInstitution fields
        university.setName(dto.getName());
        university.setEstablishedYear(dto.getEstablishedYear());
        university.setAffiliated(dto.isAffiliated());
        university.setAffiliationDetails(dto.getAffiliationDetails());
        university.setAdminId(dto.getAdminId());
        
        // Transform address
        if (dto.getAddress() != null) {
            university.setAddress(addressDtoToEntity(dto.getAddress()));
        }
        
        // Add University-specific fields here when they are added to the entity
        
        return university;
    }

    @Override
    public UniversityDto entityToDto(University entity) {
        if (entity == null) {
            return null;
        }
        
        UniversityDto dto = new UniversityDto();
        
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
        
        // Add University-specific fields here when they are added to the entity
        
        return dto;
    }
    
    /**
     * Transform UniversityDto to University entity for creation
     * @param dto the UniversityDto
     * @return University entity ready for creation
     */
    public University dtoToEntityForCreation(UniversityDto dto) {
        University university = dtoToEntity(dto);
        // Add creation-specific logic when entity is expanded
        return university;
    }
    
    /**
     * Update entity with DTO data while preserving certain fields
     * @param entity the existing University entity
     * @param dto the UniversityDto with updates
     * @return updated University entity
     */
    public University updateEntityFromDto(University entity, UniversityDto dto) {
        if (entity == null || dto == null) {
            return entity;
        }
        
        // Update modifiable fields
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getEstablishedYear() != null) {
            entity.setEstablishedYear(dto.getEstablishedYear());
        }
        entity.setAffiliated(dto.isAffiliated());
        if (dto.getAffiliationDetails() != null) {
            entity.setAffiliationDetails(dto.getAffiliationDetails());
        }
        if (dto.getAdminId() != null) {
            entity.setAdminId(dto.getAdminId());
        }
        if (dto.getAddress() != null) {
            entity.setAddress(addressDtoToEntity(dto.getAddress()));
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
