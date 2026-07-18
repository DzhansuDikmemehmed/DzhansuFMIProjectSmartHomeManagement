import { HttpInterceptorFn } from "@angular/common/http";

export const AuthInterceptors: HttpInterceptorFn = (req, next) =>{

    const cloned = req.clone({
        setHeaders: {
            Authorization: 'Basic ' + btoa('admin:admin123')
        }
    });
    return next(cloned);
}