import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService, LoginRequest } from '../common/auth-service';
import { Router, RouterLink } from '@angular/router';
import { MatFormField, MatLabel, MatError } from "@angular/material/form-field";
import { MatInput } from "@angular/material/input";
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-login',
  imports: [MatIconModule, ReactiveFormsModule, MatFormField, MatLabel, MatInput, MatError, MatButton, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
 form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    })
  }

  login() {
    if(this.form.invalid) return;

    const data: LoginRequest = this.form.value;
    this.authService.login(data).subscribe({
      next: (res) => {
        alert('Login successful!');
        this.router.navigate(['/api/devices']);
      },
      error: (err) => {
        console.error(err);
        alert('Invalid email or password')
      }
    })
  }

  cancel() {
    this.form.reset();
    this.router.navigate(['/']);
  }

   loginWithGoogle() {
    const clientId = '666154749418-tvh98v6ev14n2efsmv126lfekg8flb3l.apps.googleusercontent.com';
    const redirectUri = 'http://localhost:8080/auth/google/callback';
    const scope = 'openid email profile';

    const googleAuthUrl = 
    'https://accounts.google.com/o/oauth2/v2/auth' +
    `?client_id=${clientId}` +
    `&redirect_uri=${encodeURIComponent(redirectUri)}` +
    `&response_type=code` +
    `&scope=${encodeURIComponent(scope)}`;

    window.location.href = googleAuthUrl;
  }
}
