package com.infy.taskmsystem.activity;

public final class ActivityAction {

	/*
	 * ======================= Task lifecycle =======================
	 */
	public static final String TASK_CREATED = "TASK_CREATED";
	public static final String TASK_STATUS_CHANGED = "TASK_STATUS_CHANGED";
	public static final String TASK_PRIORITY_CHANGED = "TASK_PRIORITY_CHANGED";
	public static final String TASK_ASSIGNED = "TASK_ASSIGNED";
	public static final String TASK_DELETED = "TASK_DELETED";

	/*
	 * ======================= Task attachments =======================
	 */
	public static final String TASK_ATTACHMENT_ADDED = "TASK_ATTACHMENT_ADDED";
	public static final String TASK_ATTACHMENT_REMOVED = "TASK_ATTACHMENT_REMOVED";

	/*
	 * ======================= Comments =======================
	 */
	public static final String COMMENT_ADDED = "COMMENT_ADDED";

	public static final String TASK_ATTACHMENT_DOWNLOADED = "TASK_ATTACHMENT_DOWNLOADED";
	public static final String TASK_COMMENT_EDITED = "TASK_COMMENT_EDITED";
	public static final String TASK_REOPENED = "TASK_REOPENED";

	private ActivityAction() {
		// Prevent instantiation
	}
}
