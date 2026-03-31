import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { TaskAssignmentService } from '../../services/task-assignment.service';
import { UserLookup } from '../../services/models/user-lookup.model';
import { Assignee } from '../../services/models/assignee.model';
import { Subject, debounceTime, distinctUntilChanged, switchMap, catchError, of, map } from 'rxjs';

@Component({
  selector: 'app-task-assign',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './task-assign.component.html',
  styleUrls: ['./task-assign.component.css']
})
// ... same imports as you have

export class TaskAssignComponent implements OnInit {
  @Input({ required: true }) taskId!: number;

  assignees = signal<Assignee[]>([]);
  results = signal<UserLookup[]>([]);
  selectedIds = signal<Set<number>>(new Set<number>());
  searchTerm = signal<string>('');
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  currentUser: any;

  fetchCurrentUser() {
    let data = localStorage.getItem('taskflow_user')
    if (data !== null)
      this.currentUser = JSON.parse(data);
    console.log(this.currentUser)
  }

  private userService = inject(UserService);
  private assignmentService = inject(TaskAssignmentService);

  private search$ = new Subject<string>();

  ngOnInit(): void {
    this.loadAssignees();

    this.search$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap(q =>
          this.userService.search(q).pipe(
            catchError((err) => {
              this.setSearchError(err);
              return of<UserLookup[]>([]);
            })
          )
        ),
        map(list => {
          const assignedIds = new Set(this.assignees().map(a => a.id));
          return list.filter(u => !assignedIds.has(u.id));
        })
      )
      .subscribe({
        next: list => { this.results.set(list); this.error.set(null); },
      });
  }

  private setSearchError(err: any) {
    const status = err?.status;
    const body = typeof err?.error === 'string' ? err.error : (err?.error?.error || err?.error?.message);
    const msg = body || (status ? `Search failed (HTTP ${status})` : 'Search failed');
    this.error.set(msg);
    console.warn('User search error:', status, body ?? err);
  }

  loadAssignees(): void {
    this.fetchCurrentUser()
    this.loading.set(true);
    this.assignmentService.list(this.taskId).subscribe({
      next: list => {
        this.assignees.set(list); this.loading.set(false);
      },
      error: err => {
        const msg = err?.error?.error || err?.error?.message || 'Failed to load assignees';
        this.error.set(msg); this.loading.set(false);
        console.error('Assignee list error:', err);

      }
    });
  }

  onSearchChange(v: string): void {
    this.searchTerm.set(v);
    const q = v.trim();
    if (!q) { this.results.set([]); this.error.set(null); return; }
    console.log('search input:', q);
    this.search$.next(q);
  }

  toggleSelect(user: UserLookup): void {
    const set = new Set(this.selectedIds());
    if (set.has(user.id)) set.delete(user.id);
    else set.add(user.id);
    this.selectedIds.set(set);
    console.log('selectedIds:', Array.from(this.selectedIds()));
  }

  /** SINGLE handler bound from the template */
  onAdd(): void {
    const hasSelection = this.selectedIds().size > 0;
    const email = this.searchTerm().trim();
    console.log('onAdd clicked. hasSelection=', hasSelection, 'typedEmail=', email);

    if (hasSelection) {
      this.addSelected();
    } else if (email) {
      this.addByTypedEmail();
    } else {
      // nothing to do; keep button disabled in template in this case
    }
  }

  /** Assigns selected users from suggestions */
  private addSelected(): void {
    const ids = Array.from(this.selectedIds());
    if (ids.length === 0) return;

    // Prevent adding already-assigned
    const assigned = new Set(this.assignees().map(a => a.id));
    const newIds = ids.filter(id => !assigned.has(id));
    if (newIds.length === 0) { this.resetPicker(); return; }

    console.log('addSelected -> adding ids', newIds);
    this.assignmentService.add(this.taskId, newIds).subscribe({
      next: list => {
        this.assignees.set(list);
        this.resetPicker();
        this.error.set(null);
        console.log('addSelected -> success');
      },
      error: err => {
        const msg = err?.error?.error || err?.error?.message || 'Failed to assign users';
        this.error.set(msg);
        console.error('addSelected -> error', err);
      }
    });
  }

  /** Assign by typed email directly (exact lookup) */
  private addByTypedEmail(): void {
    const email = this.searchTerm().trim();
    if (!email) return;

    // Already assigned?
    const already = this.assignees().some(a => a.email.toLowerCase() === email.toLowerCase());
    if (already) { this.error.set('This user is already assigned.'); return; }

    console.log('addByTypedEmail -> resolving', email);
    this.userService.getByEmail(email).subscribe({
      next: (user) => {
        console.log('addByTypedEmail -> resolved user', user);
        this.assignmentService.add(this.taskId, [user.id]).subscribe({
          next: list => {
            this.assignees.set(list);
            this.resetPicker();
            this.error.set(null);
            console.log('addByTypedEmail -> assigned');
          },
          error: err => {
            const msg = err?.error?.error || err?.error?.message || 'Failed to assign user';
            this.error.set(msg);
            console.error('addByTypedEmail -> assign error', err);
          }
        });
      },
      error: (err) => {
        const status = err?.status;
        const body = typeof err?.error === 'string' ? err.error : (err?.error?.error || err?.error?.message);
        const msg = body || (status ? `No registered user found (HTTP ${status})` : 'No registered user found with that email.');
        this.error.set(msg);
        console.warn('addByTypedEmail -> lookup error', err);
      }
    });
  }

  remove(a: Assignee): void {
    if (!confirm(`Remove ${a.email} from assignees?`)) return;
    console.log('remove assignee', a.id);
    this.assignmentService.remove(this.taskId, a.id).subscribe({
      next: list => { this.assignees.set(list); this.error.set(null); console.log('remove -> success'); },
      error: err => {
        const msg = err?.error?.error || err?.error?.message || 'Failed to remove assignee';
        this.error.set(msg);
        console.error('remove -> error', err);
      }
    });
  }

  private resetPicker() {
    this.results.set([]);
    this.selectedIds.set(new Set<number>());
    this.searchTerm.set('');
  }
}