import { Routes, Router } from '@angular/router';
import { inject } from '@angular/core';
import { TripPlannerPageComponent } from './pages/trip-planner-page/trip-planner-page.component';
import { HomePageComponent } from './pages/home-page/home-page.component';
import { AuthPageComponent } from './pages/auth-page/auth-page.component';
import { AuthService } from './services/auth.service';

export const authGuard = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isLoggedIn()) {
    return true;
  }
  return router.parseUrl('/auth');
};

export const routes: Routes = [
  { path: '', component: HomePageComponent },
  { path: 'auth', component: AuthPageComponent },
  { path: 'plan', component: TripPlannerPageComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' }
];

