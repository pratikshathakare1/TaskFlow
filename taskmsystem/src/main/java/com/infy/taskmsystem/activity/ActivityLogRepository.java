package com.infy.taskmsystem.activity;

import com.infy.taskmsystem.activity.ActivityLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

	@Query("""
			   SELECT a
			     FROM ActivityLog a
			    WHERE a.actorId = :userId
			       OR a.taskId IN (
			             SELECT t.id
			               FROM Task t
			               LEFT JOIN t.assignees s
			              WHERE t.user.id = :userId
			                 OR s.id = :userId
			         )
			    ORDER BY a.createdAt DESC
			""")
	List<ActivityLog> findRecentForUser(@Param("userId") Long userId, Pageable pageable);
}
