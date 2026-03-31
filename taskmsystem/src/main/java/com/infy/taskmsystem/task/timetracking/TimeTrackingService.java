package com.infy.taskmsystem.task.timetracking;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infy.taskmsystem.exception.TimerAlreadyRunningException;
import com.infy.taskmsystem.task.Task;
import com.infy.taskmsystem.task.TaskRepository;
import com.infy.taskmsystem.task.dto.ActiveTimerResponse;
import com.infy.taskmsystem.task.dto.TaskTimeLogResponse;
import com.infy.taskmsystem.user.User;
import com.infy.taskmsystem.user.UserRepository;

@Service
public class TimeTrackingService {

	private final TaskRepository taskRepository;
	private final UserRepository userRepository;
	private final TaskTimeLogRepository logRepository;
	private final ActiveTimerRepository timerRepository;

	public TimeTrackingService(TaskRepository taskRepository, UserRepository userRepository,
			TaskTimeLogRepository logRepository, ActiveTimerRepository timerRepository) {
		this.taskRepository = taskRepository;
		this.userRepository = userRepository;
		this.logRepository = logRepository;
		this.timerRepository = timerRepository;
	}

	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public void startTimer(Long taskId) {
		User user = currentUser();
		Task task = task(taskId);

		timerRepository.findByTaskIdAndUserId(taskId, user.getId()).ifPresent(t -> {
			throw new TimerAlreadyRunningException("Timer already running");
		});

		ActiveTimer timer = new ActiveTimer();
		timer.setTask(task);
		timer.setUser(user);
		timer.setStartTime(LocalDateTime.now());

		timerRepository.save(timer);
	}

	@PreAuthorize("hasAnyRole('ADMIN','MANAGER','MEMBER')")
	public void stopTimer(Long taskId) {
		User user = currentUser();

		Optional<ActiveTimer> optTimer = timerRepository.findByTaskIdAndUserId(taskId, user.getId());

		if (optTimer.isEmpty()) {
			// ✅ No running timer → nothing to stop
			return;
		}

		ActiveTimer timer = optTimer.get();

		long minutes = Math.max(Duration.between(timer.getStartTime(), LocalDateTime.now()).toMinutes(), 1);

		TaskTimeLog log = new TaskTimeLog();
		log.setTask(timer.getTask());
		log.setLoggedBy(user);
		log.setDurationMinutes((int) minutes);
		log.setLogDate(LocalDate.now());
		log.setManual(false);
		log.setCreatedAt(LocalDateTime.now());

		logRepository.save(log);
		timerRepository.delete(timer);
	}

	public void manualLog(Long taskId, int minutes, LocalDate date, String note) {
		if (minutes <= 0) {
			throw new IllegalArgumentException("Duration must be greater than zero");
		}

		TaskTimeLog log = new TaskTimeLog();
		log.setTask(task(taskId));
		log.setLoggedBy(currentUser());
		log.setDurationMinutes(minutes);
		log.setLogDate(date);
		log.setNote(note);
		log.setManual(true);
		log.setCreatedAt(LocalDateTime.now());

		logRepository.save(log);
	}

	public List<TaskTimeLogResponse> logs(Long taskId) {
		User user = currentUser();

		return logRepository.findByTask_IdAndLoggedBy_IdOrderByCreatedAtDesc(taskId, user.getId()).stream()
				.map(l -> new TaskTimeLogResponse(l.getId(), l.getDurationMinutes(), l.getLogDate(), l.isManual(),
						l.getNote(), l.getLoggedBy().getFullName()))
				.collect(Collectors.toList());
	}

	public int totalMinutes(Long taskId) {
		return logRepository.totalMinutes(taskId);
	}

	private Task task(Long id) {
		return taskRepository.findById(id).orElseThrow();
	}

	private User currentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepository.findByEmail(email).orElseThrow();
	}

	public Optional<ActiveTimerResponse> getActiveTimer(Long taskId) {
		User user = currentUser();

		return timerRepository.findByTaskIdAndUserId(taskId, user.getId()).map(timer -> {
			long elapsedSeconds = Duration.between(timer.getStartTime(), LocalDateTime.now()).getSeconds();

			return new ActiveTimerResponse(timer.getStartTime(), elapsedSeconds);
		});
	}

	@Transactional
	public void stopAllActiveTimersForUser(User user) {

		List<ActiveTimer> timers = timerRepository.findAllByUserId(user.getId());

		for (ActiveTimer timer : timers) {

			long minutes = Duration.between(timer.getStartTime(), LocalDateTime.now()).toMinutes();

			if (minutes <= 0) {
				minutes = 1; // minimum duration
			}

			TaskTimeLog log = new TaskTimeLog();
			log.setTask(timer.getTask());
			log.setLoggedBy(user);
			log.setDurationMinutes((int) minutes);
			log.setLogDate(LocalDate.now());
			log.setManual(false);
			log.setCreatedAt(LocalDateTime.now());

			logRepository.save(log);
		}

		timerRepository.deleteAllByUserId(user.getId());
	}

}