package com.tymelyne.beans.content;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Id;
import javax.persistence.ManyToOne;

import com.tymelyne.beans.User;
import com.tymelyne.beans.enums.ContentType;

import lombok.Data;

@Data
public abstract class ClassroomContent {
    @Id
    private String contentId;
    private String classroomId;

    @ManyToOne
    private User author;

    private String title;
    private LocalDateTime createdDate;
    private ContentType contentType;
    private Boolean isVisible;

    public abstract void render();
    public void delete() { }
    public void share(List<String> userIds) { }
}
