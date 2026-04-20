// src/app/modules/layout/layout.component.ts
import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { LoginResponse } from '../../shared/models';

@Component({
  selector: 'app-layout',
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.scss']
})
export class LayoutComponent {
  sidebarCollapsed = false;
  user: LoginResponse | null;

  constructor(private authService: AuthService) {
    this.user = this.authService.currentUser;
  }

  get initials(): string {
    const name = this.user?.fullName || this.user?.username || 'U';
    return name.split(' ').map((n: string) => n[0]).join('').toUpperCase().slice(0, 2);
  }

  logout(): void { this.authService.logout(); }
}
