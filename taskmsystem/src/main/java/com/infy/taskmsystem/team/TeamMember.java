package com.infy.taskmsystem.team;

import com.infy.taskmsystem.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "team_members",
       uniqueConstraints = @UniqueConstraint(name="uq_team_members_team_user", columnNames = {"team_id","user_id"}))
public class TeamMember {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="team_id", nullable=false)
    private Team team;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private TeamRole role = TeamRole.MEMBER;

    @Column(name="joined_at", nullable=false, updatable=false)
    private Instant joinedAt = Instant.now();

    public TeamMember() {}
    public TeamMember(Team team, User user, TeamRole role) {
        this.team = team; this.user = user; this.role = role;
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public User getUser() { return user; }
    public TeamRole getRole() { return role; }
    public void setRole(TeamRole role) { this.role = role; }
    public Instant getJoinedAt() { return joinedAt; }
}