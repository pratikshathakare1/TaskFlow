package com.infy.taskmsystem.team;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.infy.taskmsystem.user.User;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
	List<TeamMember> findByTeam_Id(Long teamId);

	Optional<TeamMember> findByTeam_IdAndRole(Long teamId, TeamRole role);

	boolean existsByTeam_IdAndUser_Id(Long teamId, Long userId);

	List<TeamMember> findByUser(User user);

	// NEW: team names by user id (for Admin Users grid)
	@Query("""
			select tm.team.name
			from TeamMember tm
			where tm.user.id = :userId
			order by tm.team.name asc
			""")
	List<String> findTeamNamesByUserId(Long userId);

	Optional<TeamMember> findByTeam_IdAndUser_Id(Long teamId, Long userId);
}
