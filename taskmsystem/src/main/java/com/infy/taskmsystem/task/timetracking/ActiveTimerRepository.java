package com.infy.taskmsystem.task.timetracking;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ActiveTimerRepository extends JpaRepository<ActiveTimer, Long> {

	Optional<ActiveTimer> findByTaskIdAndUserId(Long taskId, Long userId);

	void deleteByTaskIdAndUserId(Long taskId, Long userId);

	List<ActiveTimer> findAllByUserId(Long userId);

	void deleteAllByUserId(Long userId);
}