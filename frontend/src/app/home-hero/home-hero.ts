import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../common/auth-service';
import { Observable } from 'rxjs';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-home-hero',
  imports: [RouterLink, AsyncPipe],
  templateUrl: './home-hero.html',
  styleUrl: './home-hero.css',
})
export class HomeHero {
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

