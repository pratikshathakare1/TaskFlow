/* src/app/tasks/analytics-panel/analytics-panel.component.ts */
import {
  Component, OnDestroy, AfterViewInit, ViewChild, ElementRef, NgZone, signal
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnalyticsService, TaskSummaryDTO } from '../../services/analytics.service';

/** Auto bundle registers all controllers/elements/plugins */
import Chart from 'chart.js/auto';
import type { ChartOptions, ChartConfiguration } from 'chart.js';

@Component({
  selector: 'app-analytics-panel',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './analytics-panel.component.html',
  styleUrls: ['./analytics-panel.component.css']
})
export class AnalyticsPanelComponent implements AfterViewInit, OnDestroy {
  expanded = signal(false);
  loading  = signal(false);
  error    = signal<string | null>(null);
  data     = signal<TaskSummaryDTO | null>(null);

  @ViewChild('statusCanvas')   statusCanvas?: ElementRef<HTMLCanvasElement>;
  @ViewChild('priorityCanvas') priorityCanvas?: ElementRef<HTMLCanvasElement>;

  private rendered = false;
  private statusChart?: Chart<'doughnut'>;
  private priorityChart?: Chart<'bar'>;

  constructor(private api: AnalyticsService, private zone: NgZone) {}
  ngAfterViewInit(): void {}

  toggle(): void {
    const now = !this.expanded();
    this.expanded.set(now);
    if (now && !this.rendered) this.fetchAndRender();
  }

  refresh(): void {
    if (!this.expanded()) this.expanded.set(true);
    this.fetchAndRender(true);
  }

  private fetchAndRender(forceUpdate = false): void {
    console.log('[Analytics] fetchAndRender called');
    this.loading.set(true);
    this.error.set(null);

    this.api.getTaskSummary().subscribe({
      next: dto => {
        this.data.set(dto);
        this.loading.set(false);

        requestAnimationFrame(() => {
          setTimeout(() => {
            if (this.rendered && forceUpdate) {
              this.updateCharts();
            } else {
              this.renderCharts().then(() => (this.rendered = true));
            }
          }, 0);
        });
      },
      error: _ => {
        this.loading.set(false);
        this.error.set('Unable to load analytics. Please try again.');
      }
    });
  }

  private async waitForNonZeroSize(el: HTMLCanvasElement, maxMs = 1200): Promise<void> {
    return new Promise((resolve) => {
      if (el.clientWidth > 0 && el.clientHeight > 0) return resolve();

      const start = performance.now();
      const ro = new ResizeObserver(() => {
        if (el.clientWidth > 0 && el.clientHeight > 0) {
          ro.disconnect(); resolve();
        }
      });
      ro.observe(el);

      const tick = () => {
        if (el.clientWidth > 0 && el.clientHeight > 0) {
          ro.disconnect(); resolve();
        } else if (performance.now() - start >= maxMs) {
          ro.disconnect(); resolve(); // give up; still attempt to draw
        } else {
          requestAnimationFrame(tick);
        }
      };
      requestAnimationFrame(tick);
    });
  }

  private async renderCharts(): Promise<void> {
    console.log('[Analytics] renderCharts called, data:', this.data());
    const d = this.data();
    if (!d) return;

    this.statusChart?.destroy();
    this.priorityChart?.destroy();

    const statusEl   = this.statusCanvas?.nativeElement;
    const priorityEl = this.priorityCanvas?.nativeElement;

    if (!statusEl || !priorityEl) {
      console.warn('[Analytics] canvas not available yet — retrying…');
      await new Promise(r => requestAnimationFrame(() => r(null)));
      return this.renderCharts();
    }

    console.log('[Analytics] canvas refs',
      !!statusEl, !!priorityEl, statusEl.clientWidth, statusEl.clientHeight);

    await this.waitForNonZeroSize(statusEl);
    await this.waitForNonZeroSize(priorityEl);

    // ---------- Plugins ----------
    const centerBadge = {
      id: 'centerBadge',
      afterDraw: (chart: Chart) => {
        const ctx  = chart.ctx as CanvasRenderingContext2D;
        const area = chart.chartArea;
        const meta = chart.getDatasetMeta(0);
        if (!meta?.data?.length) return;

        const cx = (area.left + area.right) / 2;
        const cy = (area.top  + area.bottom) / 2;

        ctx.save();
        ctx.beginPath();
        ctx.fillStyle = '#f1f5f9';
        ctx.arc(cx, cy, 48, 0, Math.PI * 2);
        ctx.fill();

        ctx.fillStyle = '#334155';
        ctx.font = '600 18px system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(String(d.totalTasks ?? 0), cx, cy - 6);

        ctx.fillStyle = '#64748b';
        ctx.font = '500 11px system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial';
        ctx.fillText('tasks', cx, cy + 12);
        ctx.restore();
      }
    };

    const barValueLabels = {
      id: 'barValueLabels',
      afterDatasetsDraw: (chart: Chart) => {
        const ctx  = chart.ctx as CanvasRenderingContext2D;
        const meta = chart.getDatasetMeta(0);
        if (!meta?.data) return;

        ctx.save();
        ctx.fillStyle = '#111827';
        ctx.font = '600 12px system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial';

        meta.data.forEach((bar: any, i: number) => {
          const { x, y } = bar.tooltipPosition();
          const val = (chart.data.datasets?.[0]?.data?.[i] as number) ?? 0;
          ctx.textAlign = 'center';
          ctx.textBaseline = 'bottom';
          ctx.fillText(String(val), x, y - 6);
        });

        ctx.restore();
      }
    };

    // Draw outside Angular to avoid change detection during animation
    this.zone.runOutsideAngular(() => {
      // ---------- Doughnut (Task Status Breakdown) ----------
      const doughnutOptions: ChartOptions<'doughnut'> = {
  plugins: {
    legend: {
      position: 'right',
      labels: { usePointStyle: true, boxWidth: 10, boxHeight: 10 }
    },
    tooltip: {
      callbacks: {
        label: (ctx) => {
          const v = (ctx.parsed as number) || 0;
          return `${ctx.label}: ${v} ${v === 1 ? 'task' : 'tasks'}`;
        }
      }
    }
  },

  // 🚀 Important: allow CSS to enforce the final circle size
  maintainAspectRatio: false,
  cutout: '62%',
  layout: { padding: 10 }
};

      const doughnutConfig: ChartConfiguration<'doughnut'> = {
        type: 'doughnut',
        data: {
          labels: ['To‑Do', 'In Progress', 'Done'],
          datasets: [{
            data: [
              d.byStatus?.todo ?? 0,
              d.byStatus?.inProgress ?? 0,
              d.byStatus?.done ?? 0
            ] as number[],
            backgroundColor: ['#3B82F6', '#F59E0B', '#22C55E'],
            borderWidth: 0
          }]
        },
        options: doughnutOptions,
        plugins: [centerBadge]
      };

      this.statusChart = new Chart(statusEl, doughnutConfig);

      // ---------- Bar (Tasks by Priority) ----------
      const barOptions: ChartOptions<'bar'> = {
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { display: false } },
          y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: 'rgba(0,0,0,0.06)' } }
        },
        layout: { padding: { top: 10, right: 10, left: 10, bottom: 4 } }
      };

      const barConfig: ChartConfiguration<'bar'> = {
        type: 'bar',
        data: {
          labels: ['HIGH', 'MEDIUM', 'LOW'],
          datasets: [{
            data: [
              d.byPriority?.high ?? 0,
              d.byPriority?.medium ?? 0,
              d.byPriority?.low ?? 0
            ] as number[],
            backgroundColor: ['#EF4444', '#F59E0B', '#22C55E'],
            borderRadius: 10,
            borderSkipped: false
          }]
        },
        options: barOptions,
        plugins: [barValueLabels]
      };

      this.priorityChart = new Chart(priorityEl, barConfig);
    });
  }

  private updateCharts(): void {
    const d = this.data();
    if (!d) return;

    if (this.statusChart) {
      this.statusChart.data.datasets[0].data = [
        d.byStatus?.todo ?? 0,
        d.byStatus?.inProgress ?? 0,
        d.byStatus?.done ?? 0
      ];
      this.statusChart.update();
    }

    if (this.priorityChart) {
      this.priorityChart.data.datasets[0].data = [
        d.byPriority?.high ?? 0,
        d.byPriority?.medium ?? 0,
        d.byPriority?.low ?? 0
      ];
      this.priorityChart.update();
    }
  }

  ngOnDestroy(): void {
    this.statusChart?.destroy();
    this.priorityChart?.destroy();
  }
}