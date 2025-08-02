package com.tymelyne.beans.institutes;

import java.util.List;

import javax.persistence.Id;

import com.tymelyne.beans.enums.SchoolType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class School extends EducationalInstitution {
    @Id
    private String id;
    private SchoolType schoolType;
    private String principalId;
    private List<String> classroomIds;
    private List<String> schoolMemberIds;
    private String creatorId;
}
