package com.tymelyne.service;

public class ContentManagementService {
    public ClassroomContent createContent(UUID classroomId, UUID authorId, ContentData data);
    public void updateContent(UUID contentId, ContentData newData);
    public void deleteContent(UUID contentId);
    public List<ClassroomContent> getClassroomContent(UUID classroomId, ContentFilter filter);
    public void likeContent(UUID contentId, UUID userId);
    public Comment addComment(UUID contentId, UUID userId, String text);

}
