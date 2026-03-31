package com.infy.taskmsystem.task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.infy.taskmsystem.task.dto.DueAlertDTO;

//src/main/java/.../task/TaskAlertsQueriesImpl.java
import jakarta.persistence.EntityManager;

@Repository
public class TaskAlertsQueriesImpl implements TaskAlertsQueries {
	private final EntityManager em;

	public TaskAlertsQueriesImpl(EntityManager em) {
		this.em = em;
	}

	@Override
	public List<DueAlertDTO> dueAlertsForUser(Long userId, int soonDays) {
		LocalDate today = LocalDate.now();
		LocalDate soon = today.plusDays(soonDays);

		List<DueAlertDTO> out = new ArrayList<>();

		// OVERDUE: due < today and not DONE
		em.createQuery(
				"SELECT t.id, t.title, t.status, t.priority, t.dueDate "
						+ "FROM Task t WHERE t.user.id = :uid AND t.status <> :done AND t.dueDate < :today",
				Object[].class).setParameter("uid", userId).setParameter("done", TaskStatus.DONE)
				.setParameter("today", today).getResultList().forEach(r -> out.add(map(r, "OVERDUE")));

		// TODAY: due == today and not DONE
		em.createQuery(
				"SELECT t.id, t.title, t.status, t.priority, t.dueDate "
						+ "FROM Task t WHERE t.user.id = :uid AND t.status <> :done AND t.dueDate = :today",
				Object[].class).setParameter("uid", userId).setParameter("done", TaskStatus.DONE)
				.setParameter("today", today).getResultList().forEach(r -> out.add(map(r, "TODAY")));

		// SOON: today < due <= soon and not DONE
		em.createQuery("SELECT t.id, t.title, t.status, t.priority, t.dueDate "
				+ "FROM Task t WHERE t.user.id = :uid AND t.status <> :done "
				+ "AND t.dueDate > :today AND t.dueDate <= :soon", Object[].class).setParameter("uid", userId)
				.setParameter("done", TaskStatus.DONE).setParameter("today", today).setParameter("soon", soon)
				.getResultList().forEach(r -> out.add(map(r, "SOON")));

		return out;
	}

	private DueAlertDTO map(Object[] r, String bucket) {
		return new DueAlertDTO((Long) r[0], (String) r[1], String.valueOf(r[2]), String.valueOf(r[3]),
				(java.time.LocalDate) r[4], bucket);
	}
}
