// src/app/modules/auth/login/login.component.ts
import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AuthService } from '../../../core/services/auth.service';
import { RegisterRequest } from '../../../shared/models';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  loginForm: FormGroup;
  loading = false;
  showPass = false;
  registerMode = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {
    this.loginForm = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required],
      email: ['', [Validators.email]],
      fullName: ['']
    });
    if (this.authService.isLoggedIn()) this.router.navigate(['/']);
  }

  toggleMode(): void {
    this.registerMode = !this.registerMode;
    const emailControl = this.loginForm.get('email');

    if (this.registerMode) {
      emailControl?.setValidators([Validators.required, Validators.email]);
    } else {
      emailControl?.clearValidators();
      this.loginForm.get('email')?.reset();
      this.loginForm.get('fullName')?.reset();
    }

    emailControl?.updateValueAndValidity();
  }

  onSubmit(): void {
    if (this.loginForm.invalid) { this.loginForm.markAllAsTouched(); return; }
    this.loading = true;
    if (this.registerMode) {
      const payload: RegisterRequest = {
        username: this.loginForm.value.username,
        password: this.loginForm.value.password,
        email: this.loginForm.value.email,
        fullName: this.loginForm.value.fullName
      };
      this.authService.register(payload).subscribe({
        next: () => { this.router.navigate(['/']); },
        error: (err) => {
          this.loading = false;
          this.toastr.error(err?.error?.message || 'Registration failed', 'Authentication Error');
        }
      });
    } else {
      this.authService.login(this.loginForm.value).subscribe({
        next: () => { this.router.navigate(['/']); },
        error: (err) => {
          this.loading = false;
          this.toastr.error(err?.error?.message || 'Login failed', 'Authentication Error');
        }
      });
    }
  }

  isInvalid(field: string): boolean {
    const c = this.loginForm.get(field);
    return !!(c && c.invalid && c.touched);
  }
}
