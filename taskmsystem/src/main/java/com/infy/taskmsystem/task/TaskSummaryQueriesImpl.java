package com.infy.taskmsystem.task;

import com.infy.taskmsystem.task.dto.TaskSummaryDTO;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Repository
public class TaskSummaryQueriesImpl implements TaskSummaryQueries {

    private final EntityManager em;

    public TaskSummaryQueriesImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional(readOnly = true)
    public TaskSummaryDTO summaryForUser(Long userId) {

        int todo = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.status = :status")
            .setParameter("uid", userId)
            .setParameter("status", TaskStatus.TODO)
            .getSingleResult()).intValue();

        int inProgress = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.status = :status")
            .setParameter("uid", userId)
            .setParameter("status", TaskStatus.IN_PROGRESS)
            .getSingleResult()).intValue();

        int done = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.status = :status")
            .setParameter("uid", userId)
            .setParameter("status", TaskStatus.DONE)
            .getSingleResult()).intValue();

        int high = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.priority = :p")
            .setParameter("uid", userId)
            .setParameter("p", TaskPriority.HIGH)
            .getSingleResult()).intValue();

        int medium = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.priority = :p")
            .setParameter("uid", userId)
            .setParameter("p", TaskPriority.MEDIUM)
            .getSingleResult()).intValue();

        int low = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.priority = :p")
            .setParameter("uid", userId)
            .setParameter("p", TaskPriority.LOW)
            .getSingleResult()).intValue();

        // Overdue: dueDate < today AND status != DONE
        int overdue = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t " +
                "WHERE t.user.id = :uid AND t.status <> :done AND t.dueDate < :today")
            .setParameter("uid", userId)
            .setParameter("done", TaskStatus.DONE)
            .setParameter("today", LocalDate.now())
            .getSingleResult()).intValue();

        // Tasks created in the last 7 days
        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);
        int weekCount = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t WHERE t.user.id = :uid AND t.createdAt >= :since")
            .setParameter("uid", userId)
            .setParameter("since", since)
            .getSingleResult()).intValue();

        // ---- NEW: Due-date alerts -------------------------------------------
        LocalDate today = LocalDate.now();
        LocalDate soon  = today.plusDays(3); // adjust the window if you like

        // Due today (not DONE)
        int dueToday = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t " +
                "WHERE t.user.id = :uid AND t.status <> :done AND t.dueDate = :today")
            .setParameter("uid", userId)
            .setParameter("done", TaskStatus.DONE)
            .setParameter("today", today)
            .getSingleResult()).intValue();

        // Due soon: today < dueDate <= soon (not DONE)
        int dueSoon = ((Number) em.createQuery(
                "SELECT COUNT(t) FROM Task t " +
                "WHERE t.user.id = :uid AND t.status <> :done " +
                "AND t.dueDate > :today AND t.dueDate <= :soon")
            .setParameter("uid", userId)
            .setParameter("done", TaskStatus.DONE)
            .setParameter("today", today)
            .setParameter("soon", soon)
            .getSingleResult()).intValue();
        // ---------------------------------------------------------------------

        int total = todo + inProgress + done;
        double completionRate = total == 0 ? 0.0 : Math.round((done * 1000.0 / total)) / 10.0;

        TaskSummaryDTO.ByStatus byStatus = new TaskSummaryDTO.ByStatus(todo, inProgress, done);
        TaskSummaryDTO.ByPriority byPriority = new TaskSummaryDTO.ByPriority(high, medium, low);

        // Use the new full constructor so dueToday/dueSoon reach the frontend
        return new TaskSummaryDTO(
            total,
            byStatus,
            byPriority,
            completionRate,
            overdue,
            weekCount,
            dueToday,
            dueSoon
        );
    }
}