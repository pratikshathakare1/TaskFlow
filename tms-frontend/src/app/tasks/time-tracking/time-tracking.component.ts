import {
  Component,
  Input,
  OnInit,
  OnDestroy,
  NgZone
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TaskTimeService } from '../../services/task-time.service';

@Component({
  selector: 'app-time-tracking',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './time-tracking.component.html',
  styleUrls: ['./time-tracking.component.css']
})
export class TimeTrackingComponent implements OnInit, OnDestroy {

  @Input() taskId!: number;

  running = false;
  elapsedSeconds = 0;
  totalMinutes = 0;

  manual = {
    hours: 0,
    minutes: 0,
    date: '',
    note: ''
  };

  logs: any[] = [];

  private interval?: number;

  constructor(
    private timeService: TaskTimeService,
    private zone: NgZone
  ) {}

  /* ================= LIFECYCLE ================= */

  ngOnInit(): void {
    if (!this.taskId) return;

    this.loadLogs();
    this.loadTotal();

    // Resume timer if backend says it is running
    this.timeService.getActiveTimer(this.taskId).subscribe(timer => {
      if (timer) {
        this.running = true;
        this.elapsedSeconds = timer.elapsedSeconds;
        this.startStopwatch();
      }
    });
  }

  ngOnDestroy(): void {
    this.clearStopwatch();
  }

  /* ================= STOPWATCH ================= */

  startTimer(): void {
    if (this.running) return;

    this.running = true;

    this.timeService.startTimer(this.taskId).subscribe(() => {
      this.elapsedSeconds = 0;
      this.startStopwatch();
    });
  }

  stopTimer(): void {
    if (!this.running) return;

    this.running = false;
    this.clearStopwatch();
    this.elapsedSeconds = 0;

    this.timeService.stopTimer(this.taskId).subscribe(() => {
      this.loadLogs();
      this.loadTotal();
    });
  }

  private startStopwatch(): void {
    if (this.interval) return;

    this.zone.runOutsideAngular(() => {
      this.interval = window.setInterval(() => {
        this.zone.run(() => {
          this.elapsedSeconds++;
        });
      }, 1000);
    });
  }

  private clearStopwatch(): void {
    if (this.interval) {
      clearInterval(this.interval);
      this.interval = undefined;
    }
  }

  /* ================= MANUAL LOG ================= */

  logManual(): void {
    const total = this.manual.hours * 60 + this.manual.minutes;
    if (total <= 0 || !this.manual.date) return;

    this.timeService.manual(this.taskId, {
      durationMinutes: total,
      logDate: this.manual.date,
      note: this.manual.note?.trim() || undefined
    }).subscribe(() => {
      this.manual = { hours: 0, minutes: 0, date: '', note: '' };
      this.loadLogs();
      this.loadTotal();
    });
  }

  /* ================= DATA ================= */

  private loadLogs(): void {
    this.timeService.getLogs(this.taskId).subscribe(logs => {
      this.logs = logs;
    });
  }

  private loadTotal(): void {
    this.timeService.getTotalMinutes(this.taskId)
      .subscribe(r => this.totalMinutes = r.totalMinutes);
  }

  /* ================= FORMATTERS ================= */

  get formattedTimer(): string {
    const h = Math.floor(this.elapsedSeconds / 3600);
    const m = Math.floor((this.elapsedSeconds % 3600) / 60);
    const s = this.elapsedSeconds % 60;
    return `${this.pad(h)} : ${this.pad(m)} : ${this.pad(s)}`;
  }

  get formattedTotal(): string {
    return `${Math.floor(this.totalMinutes / 60)}h ${this.totalMinutes % 60}m`;
  }

  private pad(n: number): string {
    return n.toString().padStart(2, '0');
  }
}
