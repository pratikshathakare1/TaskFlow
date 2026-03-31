package com.infy.taskmsystem.team.dto;

import java.util.List;

public class CreateTeamRequest {
    private String name;
    private String description;
    private Long managerId;        // optional if you want to create team first, assign later
    private Long leadId;           // optional
    private List<Long> memberIds;  // optional

    public String getName() { return name; }
    public void setName(String name){ this.name = name; }
    public String getDescription(){ return description; }
    public void setDescription(String description){ this.description = description; }
    public Long getManagerId(){ return managerId; }
    public void setManagerId(Long managerId){ this.managerId = managerId; }
    public Long getLeadId(){ return leadId; }
    public void setLeadId(Long leadId){ this.leadId = leadId; }
    public List<Long> getMemberIds(){ return memberIds; }
    public void setMemberIds(List<Long> memberIds){ this.memberIds = memberIds; }
}