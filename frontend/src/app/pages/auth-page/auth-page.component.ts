import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthModalComponent } from '../../components/auth-modal/auth-modal.component';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [CommonModule, AuthModalComponent],
  template: `
    <div class="auth-page">
      <app-auth-modal
        [canDismiss]="true"
        (closed)="onClosed()">
      </app-auth-modal>
    </div>
  `,
  styles: [`
    .auth-page {
      position: relative;
      min-height: calc(100vh - 72px);
    }
  `]
})
export class AuthPageComponent {
  constructor(private router: Router) {}

  onClosed() {
    this.router.navigateByUrl('/');
  }
}

