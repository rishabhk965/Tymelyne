package com.tymelyne.dtos.content;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Post DTO extending ClassroomContent
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostDto extends ClassroomContentDto {
    // Currently inherits all fields from ClassroomContentDto
    // Add additional fields specific to Post as needed
}
