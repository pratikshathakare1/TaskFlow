import { Injectable } from '@angular/core';

export type ThemeMode = 'LIGHT' | 'DARK' | 'SYSTEM';

@Injectable({ providedIn: 'root' })
export class ThemeService {

    private readonly STORAGE_KEY = 'taskflow_theme';
    private mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');

    init(): void {
        const saved =
            (localStorage.getItem(this.STORAGE_KEY) as ThemeMode) ?? 'LIGHT';
        this.applyTheme(saved);
    }

    setTheme(theme: ThemeMode): void {
        localStorage.setItem(this.STORAGE_KEY, theme);
        this.applyTheme(theme);
    }

    getTheme(): ThemeMode {
        return (localStorage.getItem(this.STORAGE_KEY) as ThemeMode) ?? 'LIGHT';
    }

    private applyTheme(theme: ThemeMode): void {
        const html = document.documentElement;
        html.removeAttribute('data-theme');

        // cleanup old listener
        this.mediaQuery.onchange = null;

        if (theme === 'DARK') {
            html.setAttribute('data-theme', 'dark');
            return;
        }

        if (theme === 'SYSTEM') {
            const applySystem = () => {
                if (this.mediaQuery.matches) {
                    html.setAttribute('data-theme', 'dark');
                } else {
                    html.removeAttribute('data-theme');
                }
            };

            applySystem();
            this.mediaQuery.onchange = applySystem;
        }
    }
}
