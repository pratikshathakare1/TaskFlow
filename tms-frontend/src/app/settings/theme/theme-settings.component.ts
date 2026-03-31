import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ThemeService, ThemeMode } from '../services/theme.service';
import { SettingsService } from '../services/settings.service';

@Component({
  selector: 'app-theme-settings',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './theme-settings.component.html',
})
export class ThemeSettingsComponent implements OnInit {

  private themeService = inject(ThemeService);
  private settingsService = inject(SettingsService);

  currentTheme = signal<ThemeMode>('LIGHT');
  saving = signal(false);

  ngOnInit(): void {
    this.currentTheme.set(this.themeService.getTheme());
  }

  selectTheme(theme: ThemeMode): void {
    if (theme === this.currentTheme()) return;

    this.currentTheme.set(theme);

    // ✅ Apply immediately
    this.themeService.setTheme(theme);

    // ✅ Persist to backend
    this.saving.set(true);
    this.settingsService.updateTheme(theme).subscribe({
      next: () => this.saving.set(false),
      error: () => this.saving.set(false) // fail silently (UX choice)
    });
  }
}