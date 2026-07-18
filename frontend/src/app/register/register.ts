import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../common/auth-service';
import { Router } from '@angular/router';
import { RegisterRequest } from '../common/auth-service';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';

@Component({
  selector: 'app-register',
  imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatCheckboxModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register implements OnInit{

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ){}
  
  ngOnInit(): void {
    this.form = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^(?:\+359|0)\d{9}$/)]],
      password: ['', [Validators.required, Validators.pattern(/^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()]).{8,}$/)]],
      confirmPassword: ['', Validators.required],
      terms: [false, Validators.requiredTrue]
    },
  {validators: this.passwordsMatchValidator});
  }

  passwordsMatchValidator(form: FormGroup) {
    const password = form.get('password')?.value;
    const confirmPassword = form.get('confirmPassword')?.value;
    return password === confirmPassword ? null : {passwordsMismatch: true}
  }

  register() {
    if(this.form.invalid) {
      alert('Please fill all required fields');
      return;
    }

    const data: RegisterRequest = this.form.value;
    this.authService.register(data).subscribe({
      next: (res) => {
        alert('Successful registration');
        this.router.navigate(['/auth/login']);
      },
      error: err => {
        console.error(err);
        if(err.error) {
          for(const field in err.error) {
            if(this.form.controls[field]) {
              this.form.controls[field].setErrors({serverError: err.error[field]});
            }
          }
        }
      }
    });
    console.log(this.form.value); 
  }

  cancel() {
    this.form.reset();
    this.router.navigate(['/']);
  }
}
