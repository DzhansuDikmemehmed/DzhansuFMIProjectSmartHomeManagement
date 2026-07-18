import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs';

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  password: string;
  confirmPassword: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface UserResponseDTO {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    roles: string[];
    avatarUrl: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
  userResponseDTO: UserResponseDTO
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  
  private baseUrl = 'http://localhost:8080/auth';

  private loggedIn = new BehaviorSubject<boolean>(false);
  isLoggedIn$ = this.loggedIn.asObservable();
  private currentUserSubject = new BehaviorSubject<UserResponseDTO | null>(null);
  currentUser$=this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/register`, data, {withCredentials: true}).pipe(
      tap(res => {
        this.currentUserSubject.next(res.userResponseDTO);
        this.loggedIn.next(true);
      })
    );
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/login`, data, {withCredentials: true}).pipe(
      tap(res=> {
        this.currentUserSubject.next(res.userResponseDTO);
        this.loggedIn.next(true);
      })
    );
  }

  logout() {
    return this.http.post(`${this.baseUrl}/logout`,  {}, {withCredentials: true}).pipe(
      tap(() => {
        this.currentUserSubject.next(null);
        this.loggedIn.next(false);
      })
    )
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('token');
  }

  refreshToken(): Observable<AuthResponse> {
      return this.http.post<AuthResponse>(`${this.baseUrl}/refresh-token`, {}, {withCredentials: true}).pipe(
        tap(res=> {
            this.currentUserSubject.next(res.userResponseDTO);
            this.loggedIn.next(true);
        })
      )
  }

  initCurrentUser() {
  this.http.get<UserResponseDTO>('http://localhost:8080/auth/me', { withCredentials: true })
    .subscribe(user => {
      this.currentUserSubject.next(user);
      this.loggedIn.next(!!user);
    });
}
  hasRole(role: 'ROLE_ADMIN' | 'ROLE_USER'): boolean {
    const user = this.currentUserSubject.value;
    if(!user) return false;

    return user.roles.includes(role);
  }

  isAdmin(): boolean {
    return this.hasRole('ROLE_ADMIN');
  }

  isUser(): boolean {
    return this.hasRole('ROLE_USER');
  }

}
