import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SettingsService } from '../services/settings.service';

@Component({
    selector: 'app-notification-settings',
    standalone: true,
    imports: [CommonModule],
    templateUrl: './notification-settings.component.html',
})

export class NotificationSettingsComponent implements OnInit {

    private settings = inject(SettingsService);

    notifyAssigned = signal(true);
    notifyComment = signal(true);
    notifySubtask = signal(true);
    notifyOverdue = signal(true);
    notifyTeam = signal(true);

    saving = signal(false);
    private debounceTimer: any;

    ngOnInit(): void {
        this.settings.getProfile().subscribe(profile => {
            this.notifyAssigned.set(profile.notifyAssigned ?? true);
            this.notifyComment.set(profile.notifyComment ?? true);
            this.notifySubtask.set(profile.notifySubtask ?? true);
            this.notifyOverdue.set(profile.notifyOverdue ?? true);
            this.notifyTeam.set(profile.notifyTeam ?? true);
        });
    }

    toggle(): void {
        clearTimeout(this.debounceTimer);
        this.saving.set(true);

        this.debounceTimer = setTimeout(() => {
            this.settings.updateNotifications({
                notifyAssigned: this.notifyAssigned(),
                notifyComment: this.notifyComment(),
                notifySubtask: this.notifySubtask(),
                notifyOverdue: this.notifyOverdue(),
                notifyTeam: this.notifyTeam(),
            }).subscribe({
                next: () => this.saving.set(false),
                error: () => this.saving.set(false)
            });
        }, 500);
    }
}
