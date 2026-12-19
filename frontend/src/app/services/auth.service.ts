import { Injectable, inject, signal, computed } from '@angular/core';
import { tap } from 'rxjs';
import { AuthApiService, AuthResponse, AuthUser } from './auth-api.service';

const STORAGE_KEY = 'wander_auth_v1';

type StoredAuth = {
  token: string;
  user: AuthUser;
};

function loadStoredAuth(): StoredAuth | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    return JSON.parse(raw) as StoredAuth;
  } catch {
    return null;
  }
}

function saveStoredAuth(auth: StoredAuth | null) {
  try {
    if (!auth) {
      localStorage.removeItem(STORAGE_KEY);
    } else {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(auth));
    }
  } catch {
    // ignore storage failures in demo
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(AuthApiService);

  private authState = signal<StoredAuth | null>(loadStoredAuth());

  readonly user = computed(() => this.authState()?.user ?? null);
  readonly token = computed(() => this.authState()?.token ?? null);
  readonly isLoggedIn = computed(() => !!this.authState()?.token);

  register(input: { username: string; email: string; phone: string; password: string }) {
    return this.api.register(input).pipe(
      tap(res => this.setAuth(res))
    );
  }

  login(input: { identifier: string; password: string }) {
    return this.api.login({ usernameOrEmailOrPhone: input.identifier, password: input.password }).pipe(
      tap(res => this.setAuth(res))
    );
  }

  logout() {
    this.authState.set(null);
    saveStoredAuth(null);
  }

  private setAuth(res: AuthResponse) {
    const stored: StoredAuth = { token: res.token, user: res.user };
    this.authState.set(stored);
    saveStoredAuth(stored);
  }
}

