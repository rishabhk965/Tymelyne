package com.tymelyne.transformer;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Base transformer interface for converting between DTOs and Entities
 * @param <D> DTO type
 * @param <E> Entity type
 */
public interface BaseTransformer<D, E> {
    
    /**
     * Transform DTO to Entity
     * @param dto the DTO to transform
     * @return transformed entity
     */
    E dtoToEntity(D dto);
    
    /**
     * Transform Entity to DTO
     * @param entity the entity to transform
     * @return transformed DTO
     */
    D entityToDto(E entity);
    
    /**
     * Transform list of DTOs to list of Entities
     * @param dtos list of DTOs
     * @return list of transformed entities
     */
    default List<E> dtosToEntities(List<D> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream()
                .map(this::dtoToEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Transform list of Entities to list of DTOs
     * @param entities list of entities
     * @return list of transformed DTOs
     */
    default List<D> entitiesToDtos(List<E> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::entityToDto)
                .collect(Collectors.toList());
    }
}
