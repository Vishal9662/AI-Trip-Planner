import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-auth-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="auth-backdrop" (click)="onBackdropClick()">
      <div class="auth-card" (click)="$event.stopPropagation()">
        <div class="auth-header">
          <button type="button"
                  class="auth-tab"
                  [class.active]="mode() === 'login'"
                  (click)="mode.set('login')">
            Login
          </button>
          <button type="button"
                  class="auth-tab"
                  [class.active]="mode() === 'register'"
                  (click)="mode.set('register')">
            Create account
          </button>
        </div>

        <form *ngIf="mode() === 'register'"
              class="auth-form"
              (ngSubmit)="onRegister()">
          <h3>Create your account</h3>
          <div class="auth-row">
            <label>Username</label>
            <input [(ngModel)]="register.username" name="username" required />
          </div>
          <div class="auth-row">
            <label>Email</label>
            <input [(ngModel)]="register.email" name="email" type="email" required />
          </div>
          <div class="auth-row">
            <label>Phone</label>
            <input [(ngModel)]="register.phone" name="phone" required />
          </div>
          <div class="auth-row">
            <label>Password</label>
            <input [(ngModel)]="register.password" name="password" type="password" minlength="6" required />
          </div>
          <p class="auth-error" *ngIf="error()">{{ error() }}</p>
          <button type="submit" class="auth-primary" [disabled]="busy()">Sign up</button>
        </form>

        <form *ngIf="mode() === 'login'"
              class="auth-form"
              (ngSubmit)="onLogin()">
          <h3>Welcome back</h3>
          <div class="auth-row">
            <label>Username / Email / Phone</label>
            <input [(ngModel)]="login.identifier" name="identifier" required />
          </div>
          <div class="auth-row">
            <label>Password</label>
            <input [(ngModel)]="login.password" name="password" type="password" required />
          </div>
          <p class="auth-error" *ngIf="error()">{{ error() }}</p>
          <button type="submit" class="auth-primary" [disabled]="busy()">Login</button>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .auth-backdrop {
      position: fixed;
      inset: 0;
      background: rgba(15, 23, 42, 0.55);
      backdrop-filter: blur(20px);
      -webkit-backdrop-filter: blur(20px);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 50;
    }

    .auth-card {
      width: min(420px, 94vw);
      border-radius: 24px;
      background: rgba(248, 250, 252, 0.96);
      box-shadow: 0 40px 100px rgba(15, 23, 42, 0.5);
      border: 1px solid rgba(148, 163, 184, 0.5);
      padding: 1.5rem 1.75rem 1.75rem;
    }

    .auth-header {
      display: inline-flex;
      padding: 0.25rem;
      background: rgba(226, 232, 240, 0.8);
      border-radius: 999px;
      margin-bottom: 1.25rem;
    }

    .auth-tab {
      border: none;
      background: transparent;
      padding: 0.45rem 1.25rem;
      border-radius: 999px;
      font-size: 0.9rem;
      font-weight: 600;
      color: var(--color-text-soft);
      cursor: pointer;
    }

    .auth-tab.active {
      background: #0ea5e9;
      color: #f9fafb;
      box-shadow: 0 8px 18px rgba(14, 165, 233, 0.45);
    }

    .auth-form h3 {
      margin: 0 0 0.75rem 0;
      font-size: 1.2rem;
      font-weight: 700;
    }

    .auth-form {
      display: flex;
      flex-direction: column;
      gap: 0.85rem;
    }

    .auth-row {
      display: flex;
      flex-direction: column;
      gap: 0.3rem;
    }

    .auth-row label {
      font-size: 0.8rem;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      color: var(--color-text-soft);
      font-weight: 600;
    }

    .auth-row input {
      padding: 0.65rem 0.9rem;
      border-radius: 999px;
      border: 1px solid var(--color-border);
      font-size: 0.95rem;
      background: #ffffff;
      color: var(--color-text);
    }

    .auth-row input:focus {
      outline: none;
      border-color: #0ea5e9;
      box-shadow: 0 0 0 2px rgba(14, 165, 233, 0.25);
    }

    .auth-primary {
      margin-top: 0.5rem;
      padding: 0.8rem 1.1rem;
      border-radius: 999px;
      border: none;
      background: linear-gradient(135deg, #0ea5e9, #22c55e);
      color: #f9fafb;
      font-weight: 700;
      cursor: pointer;
      box-shadow: 0 16px 32px rgba(14, 165, 233, 0.45);
    }

    .auth-error {
      margin: 0;
      font-size: 0.8rem;
      color: #b91c1c;
    }
  `]
})
export class AuthModalComponent {
  private auth = inject(AuthService);

  @Input() canDismiss = true;
  @Output() closed = new EventEmitter<void>();

  mode = signal<'login' | 'register'>('login');
  busy = signal(false);
  error = signal<string | null>(null);

  register = {
    username: '',
    email: '',
    phone: '',
    password: ''
  };

  onBackdropClick() {
    if (this.canDismiss) {
      this.close();
    }
  }

  login = {
    identifier: '',
    password: ''
  };

  close() {
    if (this.busy()) return;
    this.closed.emit();
  }

  onRegister() {
    this.error.set(null);
    this.busy.set(true);
    this.auth.register(this.register).subscribe({
      next: () => {
        this.busy.set(false);
        this.close();
      },
      error: err => {
        this.busy.set(false);
        this.error.set(err?.error || 'Failed to register');
      }
    });
  }

  onLogin() {
    this.error.set(null);
    this.busy.set(true);
    this.auth.login(this.login).subscribe({
      next: () => {
        this.busy.set(false);
        this.close();
      },
      error: err => {
        this.busy.set(false);
        this.error.set(err?.error || 'Failed to login');
      }
    });
  }
}

