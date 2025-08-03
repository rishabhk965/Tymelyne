package com.tymelyne.dtos.content;

import java.time.LocalDateTime;

import com.tymelyne.beans.enums.ContentType;
import com.tymelyne.dtos.users.UserDto;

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
    private ContentType contentType;
    private Boolean isVisible;
}
