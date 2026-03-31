package com.infy.taskmsystem.task.dto;

public class TaskSummaryDTO {

    private int totalTasks;
    private ByStatus byStatus;
    private ByPriority byPriority;
    private double completionRate;
    private int overdueCount;
    private int tasksThisWeek;

    // NEW: due date alert counts
    private int dueTodayCount;
    private int dueSoonCount;

    public TaskSummaryDTO() {
    }

    /**
     * Backward-compatible constructor (without due date counts).
     */
    public TaskSummaryDTO(int totalTasks,
                          ByStatus byStatus,
                          ByPriority byPriority,
                          double completionRate,
                          int overdueCount,
                          int tasksThisWeek) {
        this.totalTasks = totalTasks;
        this.byStatus = byStatus;
        this.byPriority = byPriority;
        this.completionRate = completionRate;
        this.overdueCount = overdueCount;
        this.tasksThisWeek = tasksThisWeek;
    }

    /**
     * Full constructor including due date alert counts.
     */
    public TaskSummaryDTO(int totalTasks,
                          ByStatus byStatus,
                          ByPriority byPriority,
                          double completionRate,
                          int overdueCount,
                          int tasksThisWeek,
                          int dueTodayCount,
                          int dueSoonCount) {
        this.totalTasks = totalTasks;
        this.byStatus = byStatus;
        this.byPriority = byPriority;
        this.completionRate = completionRate;
        this.overdueCount = overdueCount;
        this.tasksThisWeek = tasksThisWeek;
        this.dueTodayCount = dueTodayCount;
        this.dueSoonCount = dueSoonCount;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(int totalTasks) {
        this.totalTasks = totalTasks;
    }

    public ByStatus getByStatus() {
        return byStatus;
    }

    public void setByStatus(ByStatus byStatus) {
        this.byStatus = byStatus;
    }

    public ByPriority getByPriority() {
        return byPriority;
    }

    public void setByPriority(ByPriority byPriority) {
        this.byPriority = byPriority;
    }

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }

    public int getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(int overdueCount) {
        this.overdueCount = overdueCount;
    }

    public int getTasksThisWeek() {
        return tasksThisWeek;
    }

    public void setTasksThisWeek(int tasksThisWeek) {
        this.tasksThisWeek = tasksThisWeek;
    }

    // NEW getters/setters
    public int getDueTodayCount() {
        return dueTodayCount;
    }

    public void setDueTodayCount(int dueTodayCount) {
        this.dueTodayCount = dueTodayCount;
    }

    public int getDueSoonCount() {
        return dueSoonCount;
    }

    public void setDueSoonCount(int dueSoonCount) {
        this.dueSoonCount = dueSoonCount;
    }

    // nested DTOs
    public static class ByStatus {
        private int todo;
        private int inProgress;
        private int done;

        public ByStatus() {
        }

        public ByStatus(int todo, int inProgress, int done) {
            this.todo = todo;
            this.inProgress = inProgress;
            this.done = done;
        }

        public int getTodo() {
            return todo;
        }

        public void setTodo(int todo) {
            this.todo = todo;
        }

        public int getInProgress() {
            return inProgress;
        }

        public void setInProgress(int inProgress) {
            this.inProgress = inProgress;
        }

        public int getDone() {
            return done;
        }

        public void setDone(int done) {
            this.done = done;
        }
    }

    public static class ByPriority {
        private int high;
        private int medium;
        private int low;

        public ByPriority() {
        }

        public ByPriority(int high, int medium, int low) {
            this.high = high;
            this.medium = medium;
            this.low = low;
        }

        public int getHigh() {
            return high;
        }

        public void setHigh(int high) {
            this.high = high;
        }

        public int getMedium() {
            return medium;
        }

        public void setMedium(int medium) {
            this.medium = medium;
        }

        public int getLow() {
            return low;
        }

        public void setLow(int low) {
            this.low = low;
        }
    }
}