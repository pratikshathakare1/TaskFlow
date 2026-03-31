package com.infy.taskmsystem.task.timetracking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskTimeLogRepository extends JpaRepository<TaskTimeLog, Long> {

	// ✅ FIXED
	List<TaskTimeLog> findByTask_IdAndLoggedBy_IdOrderByCreatedAtDesc(Long taskId, Long userId);

	@Query("""
			    SELECT COALESCE(SUM(t.durationMinutes), 0)
			    FROM TaskTimeLog t
			    WHERE t.task.id = :taskId
			""")
	int totalMinutes(@Param("taskId") Long taskId);
}