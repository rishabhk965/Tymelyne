package com.tymelyne.dtos.content;

import java.time.LocalDateTime;

import com.tymelyne.dtos.UserDto;
import com.tymelyne.dtos.enums.ContentTypeDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassroomContent DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassroomContentDto {
    private String contentId;
    private String classroomId;
    private UserDto author;
    private String title;
    private LocalDateTime createdDate;
    private ContentTypeDto contentType;
    private Boolean isVisible;
}
