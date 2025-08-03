package com.tymelyne.transformer.content;

import com.tymelyne.beans.content.Post;
import com.tymelyne.dtos.content.PostDto;
import com.tymelyne.transformer.BaseTransformer;
import com.tymelyne.transformer.UserTransformer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between Post entity and PostDto
 */
@Component
@RequiredArgsConstructor
public class PostTransformer implements BaseTransformer<PostDto, Post> {

    private final UserTransformer userTransformer;

    @Override
    public Post dtoToEntity(PostDto dto) {
        if (dto == null) {
            return null;
        }
        
        Post post = new Post();
        // Set inherited ClassroomContent fields
        post.setContentId(dto.getContentId());
        post.setClassroomId(dto.getClassroomId());
        post.setTitle(dto.getTitle());
        post.setCreatedDate(dto.getCreatedDate());
        post.setIsVisible(dto.getIsVisible());
        
        // Transform nested objects
        if (dto.getAuthor() != null) {
            post.setAuthor(userTransformer.dtoToEntity(dto.getAuthor()));
        }
        
        post.setContentType(dto.getContentType());
        
        // Add Post-specific fields here when they are added to the entity
        
        return post;
    }

    @Override
    public PostDto entityToDto(Post entity) {
        if (entity == null) {
            return null;
        }
        
        PostDto dto = new PostDto();
        // Set inherited ClassroomContent fields
        dto.setContentId(entity.getContentId());
        dto.setClassroomId(entity.getClassroomId());
        dto.setTitle(entity.getTitle());
        dto.setCreatedDate(entity.getCreatedDate());
        dto.setIsVisible(entity.getIsVisible());
        
        // Transform nested objects
        if (entity.getAuthor() != null) {
            dto.setAuthor(userTransformer.entityToDto(entity.getAuthor()));
        }
        
        dto.setContentType(entity.getContentType());
        
        // Add Post-specific fields here when they are added to the entity
        
        return dto;
    }
    
    /**
     * Transform PostDto to Post entity for creation (without ID)
     * @param dto the PostDto
     * @return Post entity ready for creation
     */
    public Post dtoToEntityForCreation(PostDto dto) {
        Post post = dtoToEntity(dto);
        if (post != null) {
            post.setContentId(null); // Let the database generate the ID
            if (post.getCreatedDate() == null) {
                post.setCreatedDate(java.time.LocalDateTime.now());
            }
            if (post.getIsVisible() == null) {
                post.setIsVisible(true); // Default to visible
            }
            // Set content type to POST
            post.setContentType(com.tymelyne.beans.enums.ContentType.POST);
        }
        return post;
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the Post entity
     * @return PostDto with summary information
     */
    public PostDto entityToSummaryDto(Post entity) {
        if (entity == null) {
            return null;
        }
        
        PostDto dto = new PostDto();
        dto.setContentId(entity.getContentId());
        dto.setClassroomId(entity.getClassroomId());
        dto.setTitle(entity.getTitle());
        dto.setCreatedDate(entity.getCreatedDate());
        dto.setIsVisible(entity.getIsVisible());
        
        dto.setContentType(entity.getContentType());
        
        // Exclude author for summary
        
        return dto;
    }
}
