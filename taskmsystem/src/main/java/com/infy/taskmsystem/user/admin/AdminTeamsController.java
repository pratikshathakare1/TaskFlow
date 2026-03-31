package com.infy.taskmsystem.user.admin;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.infy.taskmsystem.team.Team;
import com.infy.taskmsystem.team.TeamMember;
import com.infy.taskmsystem.team.TeamMemberRepository;
import com.infy.taskmsystem.team.TeamRepository;
import com.infy.taskmsystem.team.TeamRole;
import com.infy.taskmsystem.team.dto.CreateTeamRequest;
import com.infy.taskmsystem.team.dto.TeamMemberView;
import com.infy.taskmsystem.team.dto.TeamResponse;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminTeamsController {

    private final TeamRepository teams;
    private final TeamMemberRepository memberships;
    private final UserRepository users;

    public AdminTeamsController(
            TeamRepository teams,
            TeamMemberRepository memberships,
            UserRepository users
    ) {
        this.teams = teams;
        this.memberships = memberships;
        this.users = users;
    }

    /* =====================================================
       ✅ NEW: PRELOAD ALL USERS FOR TEAM CREATION (DROPDOWN)
       ===================================================== */
//    @GetMapping("/users/minimal")
//    public List<Map<String, Object>> listActiveUsersForTeams() {
//        return users.findByIsActiveTrueOrderByFullNameAsc()
//                .stream()
//                .map(u -> Map.<String, Object>of(
//                        "id", u.getId(),
//                        "fullName", u.getFullName(),
//                        "email", u.getEmail()
//                ))
//                .toList();
//    }

    /* =====================================================
       ✅ CREATE TEAM (MODIFIED – NO SEARCH API)
       ===================================================== */
    @PostMapping("/teams")
    @Transactional
    public ResponseEntity<TeamResponse> createTeam(
            @RequestBody CreateTeamRequest req
    ) {

        if (req.getName() == null || req.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Team name is required"
            );
        }

        teams.findByNameIgnoreCase(req.getName().trim()).ifPresent(t -> {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Team name already exists"
            );
        });

        Team team = new Team(
                req.getName().trim(),
                Optional.ofNullable(req.getDescription()).orElse(null)
        );

        Team saved = teams.save(team);

        /* ---------- MANAGER (single) ---------- */
        if (req.getManagerId() != null) {
            User manager = users.findById(req.getManagerId())
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Manager user not found"
                        )
                    );
            addOrReplaceRole(saved, manager, TeamRole.MANAGER);
        }

        /* ---------- LEAD (single) ---------- */
        if (req.getLeadId() != null) {
            User lead = users.findById(req.getLeadId())
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Lead user not found"
                        )
                    );
            addOrReplaceRole(saved, lead, TeamRole.LEAD);
        }

        /* ---------- MEMBERS (bulk dropdown IDs) ---------- */
        if (req.getMemberIds() != null && !req.getMemberIds().isEmpty()) {

            List<User> selectedUsers = users.findAllById(req.getMemberIds());

            if (selectedUsers.size() != req.getMemberIds().size()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "One or more selected users do not exist"
                );
            }

            for (User user : selectedUsers) {
                if (!memberships.existsByTeam_IdAndUser_Id(
                        saved.getId(), user.getId())) {

                    memberships.save(
                            new TeamMember(saved, user, TeamRole.MEMBER)
                    );
                }
            }
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    /* =====================================================
       OTHER ENDPOINTS – UNCHANGED
       ===================================================== */

    @GetMapping("/teams/{teamId}")
    public TeamResponse getTeam(@PathVariable Long teamId) {
        Team team = teams.findById(teamId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Team not found"));
        if (!team.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Team not found");
        }
        return toResponse(team);
    }

    @GetMapping("/teams")
    public List<TeamResponse> listTeams(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive
    ) {
        return teams.findAll()
                .stream()
                .filter(t -> includeInactive || t.isActive())
                .map(this::toResponse)
                .toList();
    }

    @DeleteMapping("/teams/{teamId}")
    @Transactional
    public ResponseEntity<Void> softDeleteTeam(@PathVariable Long teamId) {
        Team team = teams.findById(teamId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Team not found"));

        if (!team.isActive())
            return ResponseEntity.noContent().build();

        team.setActive(false);
        team.setDeletedAt(java.time.Instant.now());
        teams.save(team);
        return ResponseEntity.noContent().build();
    }

    /* =====================================================
       PRIVATE HELPERS
       ===================================================== */
    private void addOrReplaceRole(Team team, User user, TeamRole role) {
        memberships.findByTeam_IdAndRole(team.getId(), role)
                .ifPresent(memberships::delete);

        memberships.findByTeam_IdAndUser_Id(team.getId(), user.getId())
                .ifPresentOrElse(
                        m -> {
                            m.setRole(role);
                            memberships.save(m);
                        },
                        () -> memberships.save(
                                new TeamMember(team, user, role)
                        )
                );
    }

    private TeamResponse toResponse(Team team) {
        var members = memberships.findByTeam_Id(team.getId())
                .stream()
                .map(m -> new TeamMemberView(
                        m.getUser().getId(),
                        m.getUser().getFullName(),
                        m.getUser().getEmail(),
                        m.getRole().name()
                ))
                .toList();

        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                members
        );
    }
}