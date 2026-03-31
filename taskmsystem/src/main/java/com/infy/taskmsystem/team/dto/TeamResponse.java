package com.infy.taskmsystem.team.dto;

import java.util.List;

public class TeamResponse {
    private Long id;
    private String name;
    private String description;
    private List<TeamMemberView> members;

    public TeamResponse(Long id, String name, String description, List<TeamMemberView> members) {
        this.id = id; this.name = name; this.description = description; this.members = members;
    }

    public Long getId(){ return id; }
    public String getName(){ return name; }
    public String getDescription(){ return description; }
    public List<TeamMemberView> getMembers(){ return members; }
}