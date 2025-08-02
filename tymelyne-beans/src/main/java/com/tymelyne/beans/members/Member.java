package com.tymelyne.beans.members;

import javax.persistence.Id;

import com.tymelyne.beans.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class Member {
    @Id
    private String id;
    private String userId;
    protected UserRole role;
    private long joinedDate;
    private boolean inactive;
}
