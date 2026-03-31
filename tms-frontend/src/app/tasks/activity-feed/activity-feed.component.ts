import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivityService, ActivityLogItem } from '../../services/activity.service';
import { RelativeTimePipe } from '../../pipes/relative-time.pipe';

@Component({
  selector: 'app-activity-feed',
  standalone: true,
  imports: [CommonModule, RelativeTimePipe],
  templateUrl: './activity-feed.component.html',
  styleUrls: ['./activity-feed.component.css']
})
export class ActivityFeedComponent {
  items = signal<ActivityLogItem[] | null>(null);
  loading = signal<boolean>(false);
  error = signal<string | null>(null);

  constructor(private api: ActivityService) {
    this.refresh(); // Load once on mount
  }

  refresh(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.getActivityFeed().subscribe({
      next: data => {
        this.items.set(data ?? []);
        this.loading.set(false);
      },
      error: err => {
        this.error.set('Could not load activity. Please try again.');
        this.loading.set(false);
      }
    });
  }

  // Small helper for left border classes per action
  borderClass(action: string): string {
    // Bootstrap borders; if Tailwind is present, you can switch to border-l-4 + colors
    switch (action) {
      case 'COMMENT_ADDED':        return 'border-start border-4 border-primary';
      case 'TASK_STATUS_CHANGED':  return 'border-start border-4 border-warning';
      case 'TASK_ASSIGNED':        return 'border-start border-4 border-info';   // or a custom purple
      case 'TASK_CREATED':         return 'border-start border-4 border-success';
      case 'TASK_PRIORITY_CHANGED':return 'border-start border-4 border-danger';
      case 'TASK_DELETED':         return 'border-start border-4 border-secondary';
      default:                     return 'border-start border-4 border-light';
    }
  }

  icon(action: string): string {
    // Use Bootstrap Icons if available; otherwise simple emoji fallback
    switch (action) {
      case 'TASK_CREATED':          return 'bi-plus-circle';
      case 'TASK_STATUS_CHANGED':   return 'bi-arrow-left-right';
      case 'TASK_ASSIGNED':         return 'bi-person-check';
      case 'TASK_PRIORITY_CHANGED': return 'bi-flag';
      case 'COMMENT_ADDED':         return 'bi-chat-dots';
      case 'TASK_DELETED':          return 'bi-trash';
      default:                      return 'bi-dot';
    }
  }
}