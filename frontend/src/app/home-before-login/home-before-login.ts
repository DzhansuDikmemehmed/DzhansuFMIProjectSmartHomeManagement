import { Component, OnInit } from '@angular/core';
import { MatIcon } from "@angular/material/icon";
import { HomeHero } from "../home-hero/home-hero";
import { HomeBanner } from "../home-banner/home-banner";
import { Router, RouterLink } from "@angular/router";
import { AuthService } from '../common/auth-service';
import { Observable } from 'rxjs';
import { MatAnchor } from "@angular/material/button";
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-home-before-login',
  imports: [MatIcon, HomeHero, HomeBanner, RouterLink, MatAnchor, AsyncPipe],
  templateUrl: './home-before-login.html',
  styleUrl: './home-before-login.css',
})
export class HomeBeforeLogin implements OnInit{
 isLoggedIn$ !: Observable<boolean>;

  constructor(
    private authService: AuthService,
    private router: Router
  ){}
  ngOnInit(): void {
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
}
