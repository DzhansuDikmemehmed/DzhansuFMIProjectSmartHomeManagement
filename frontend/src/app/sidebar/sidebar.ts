import { Component, OnInit } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { Router, RouterLink } from "@angular/router";
import { MatAnchor, MatButton } from "@angular/material/button";
import { AuthService, UserResponseDTO } from '../common/auth-service';
import { Observable } from 'rxjs';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-sidebar',
  imports: [MatIcon, RouterLink, MatAnchor, MatButton, AsyncPipe],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar{

  currentUser$ !: Observable<UserResponseDTO | null>;
  isLoggedIn$ !: Observable<boolean>;

  constructor(private authService: AuthService,
    private router: Router
  ){
       this.currentUser$ = this.authService.currentUser$;
    this.isLoggedIn$ = this.authService.isLoggedIn$;
  }

  logout() { this.authService.logout().subscribe({
    next: ()=>{
      this.router.navigate(['/']);
    },
    error: err => {
      console.error('Logout failed', err);
      this.router.navigate(['/'])
    }
  })} 
};
