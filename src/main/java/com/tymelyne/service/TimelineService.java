package com.tymelyne.service;

public class TimelineService {
    public Timeline getEducationalTimeline(UUID userId);
    public TimelineEvent addTimelineEvent(UUID userId, EventData event);
    public List<ClassroomMembership> getClassroomHistory(UUID userId);
    public List<Achievement> getUserAchievements(UUID userId);

}
