import { Component, OnInit, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ProfileSettingsComponent } from '../profile/profile-settings.component';
import { SecuritySettingsComponent } from '../security/security-settings.component';
import { ThemeSettingsComponent } from '../theme/theme-settings.component';
import { NotificationSettingsComponent } from '../notifications/notification-settings.component';
import { TeamSettingsComponent } from '../team-setting/team-settings.component';

type SettingsTab =
  | 'profile'
  | 'security'
  | 'theme'
  | 'notifications'
  | 'team';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, SecuritySettingsComponent, ProfileSettingsComponent, ThemeSettingsComponent, NotificationSettingsComponent, TeamSettingsComponent],
  templateUrl: './settings.component.html',
})
export class SettingsComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private auth = inject(AuthService);

  readonly tabs: { key: SettingsTab; label: string; roles?: string[] }[] = [
    { key: 'profile', label: 'Profile' },
    { key: 'security', label: 'Security' },
    { key: 'theme', label: 'Theme' },
    { key: 'notifications', label: 'Notifications' },
    { key: 'team', label: 'Team Settings', roles: ['ADMIN', 'MANAGER'] },
  ];

  activeTab: SettingsTab = 'profile';

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const tab = params.get('tab') as SettingsTab | null;
      this.activeTab = tab ?? 'profile';
    });
  }

  canShow(tab: SettingsTab): boolean {
    const def = this.tabs.find(t => t.key === tab);
    if (!def?.roles) return true;
    const role = this.auth.getCurrentRole();
    return !!role && def.roles.includes(role);
  }

  selectTab(tab: SettingsTab) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { tab },
      queryParamsHandling: 'merge',
    });
  }
}
