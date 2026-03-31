package com.infy.taskmsystem.task.subtask;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubtaskRepository extends JpaRepository<Subtask, Long> {

	List<Subtask> findByTaskIdOrderByCreatedAtAsc(Long taskId);

	long countByTaskId(Long taskId);

	long countByTaskIdAndIsCompleteTrue(Long taskId);
}
