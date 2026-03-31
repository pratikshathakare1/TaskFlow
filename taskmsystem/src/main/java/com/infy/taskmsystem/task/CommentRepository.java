package com.infy.taskmsystem.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {
	List<Comment> findByTaskIdOrderByCreatedAtAsc(Long taskId);

	Optional<Comment> findByIdAndTaskId(Long id, Long taskId);
}