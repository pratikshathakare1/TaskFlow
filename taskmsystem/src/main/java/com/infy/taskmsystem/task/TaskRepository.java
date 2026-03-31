package com.infy.taskmsystem.task;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long>, TaskSummaryQueries, TaskAlertsQueries {

    // ✔ Existing: tasks owned by the user (creator/owner)
	List<Task> findAllByOrderByCreatedAtDesc();
    List<Task> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    // ✔ Tasks where the user is an assignee
    @Query("""
            select distinct t
            from Task t
            join t.assignees a
            where a.id = :userId
            order by t.createdAt desc
            """)
    List<Task> findAssignedToUserOrderByCreatedAtDesc(@Param("userId") Long userId);

    // ✔ Tasks owned by the user OR assigned to the user (distinct)
    @Query("""
            select distinct t
            from Task t
            left join t.assignees a
            where t.user.id = :userId or a.id = :userId
            order by t.createdAt desc
            """)
    List<Task> findOwnedOrAssignedOrderByCreatedAtDesc(@Param("userId") Long userId);

    // Optional: keep if you use it elsewhere
    List<Task> findByPriority(TaskPriority priority);
}