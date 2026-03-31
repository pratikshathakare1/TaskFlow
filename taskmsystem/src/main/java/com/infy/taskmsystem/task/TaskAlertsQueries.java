package com.infy.taskmsystem.task;

//src/main/java/.../task/TaskAlertsQueries.java
import java.util.List;

import com.infy.taskmsystem.task.dto.DueAlertDTO;
public interface TaskAlertsQueries {
List<DueAlertDTO> dueAlertsForUser(Long userId, int soonDays);
}