package com.tymelyne.beans.batches;

import javax.persistence.Id;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Classroom {
    @Id
    private String id;
    private String grade;
    private String section;
    private String schoolId;
    private List<String> classroomMemberIds;
    private Long studentsCount;
    private String creatorId;
}
