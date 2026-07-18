import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth-service';
import { catchError, switchMap, throwError } from 'rxjs';

export const authInterceptorInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const authReq = req.clone({withCredentials: true});

  return next(authReq).pipe(
    catchError((error:any)=> {
      if(error.status === 401){
        return authService.refreshToken().pipe(
          switchMap(() => {return next(req.clone({ withCredentials: true }))}),
          catchError(err=>{
            authService.logout();
            return throwError(()=> err);
          })
        )
      }
      return throwError(()=> error);
    })
  )
};
