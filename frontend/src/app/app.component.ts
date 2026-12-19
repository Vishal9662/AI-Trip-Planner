import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CommonModule } from '@angular/common';
import { WalletWidgetComponent } from './components/wallet-widget/wallet-widget.component';
import { AuthService } from './services/auth.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, WalletWidgetComponent],
  template: `
    <div class="app-shell">
      <header class="app-header">
        <div class="header-inner">
          <span class="logo-icon" aria-hidden="true">✈</span>
          <div class="branding">
            <h1 class="logo-text">Wander</h1>
            <span class="tagline">Your AI trip designer</span>
          </div>
          <div class="header-spacer"></div>
          <a
            class="auth-chip"
            *ngIf="!auth.isLoggedIn()"
            routerLink="/auth">
            Login / Sign up
          </a>
          <button
            class="auth-chip logged-in"
            type="button"
            *ngIf="auth.isLoggedIn()"
            (click)="onLogout()">
            {{ auth.user()?.username || auth.user()?.email }}
            <span class="logout-label">· Logout</span>
          </button>
          <app-wallet-widget></app-wallet-widget>
        </div>
      </header>
      <main class="app-main">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styles: [`
    .app-shell {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }
    .app-header {
      padding: 1rem 1.75rem;
      position: sticky;
      top: 0;
      z-index: 10;
      backdrop-filter: blur(18px);
      -webkit-backdrop-filter: blur(18px);
      background:
        radial-gradient(circle at top left, rgba(14, 165, 233, 0.55), transparent 55%)
        border-box,
        rgba(255, 255, 255, 0.72);
      border-bottom: 1px solid rgba(148, 163, 184, 0.35);
      box-shadow: 0 18px 45px rgba(15, 23, 42, 0.18);
    }
    .header-inner {
      max-width: 1400px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      gap: 0.75rem;
    }
    .header-spacer {
      flex: 1;
    }
    .logo-icon {
      font-size: 1.5rem;
      line-height: 1;
      opacity: 0.95;
      filter: drop-shadow(0 0 12px rgba(14, 165, 233, 0.8));
    }
    .branding {
      display: flex;
      flex-direction: column;
      gap: 0.125rem;
    }
    .logo-text {
      margin: 0;
      font-size: 1.35rem;
      font-weight: 800;
      letter-spacing: -0.03em;
      color: var(--color-primary-dark);
    }
    .tagline {
      font-size: 0.8rem;
      color: var(--color-text-muted);
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.16em;
    }
    .auth-chip {
      border-radius: 999px;
      border: 1px solid rgba(148, 163, 184, 0.6);
      background: rgba(248, 250, 252, 0.9);
      padding: 0.45rem 0.9rem;
      font-size: 0.85rem;
      font-weight: 600;
      color: var(--color-text);
      cursor: pointer;
      margin-right: 0.5rem;
      text-decoration: none;
    }
    .auth-chip.logged-in {
      background: rgba(34, 197, 94, 0.12);
      border-color: rgba(34, 197, 94, 0.4);
    }
    .logout-label {
      color: var(--color-text-soft);
      margin-left: 0.25rem;
    }
    .app-main {
      flex: 1;
      justify-content: stretch;
      align-items: stretch;
      overflow: hidden;
    }
  `]
})
export class AppComponent {
  constructor(public auth: AuthService) {}
}
