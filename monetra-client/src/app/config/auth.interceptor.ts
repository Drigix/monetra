import { HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { catchError, finalize, map, Observable, shareReplay, switchMap, take, tap, throwError } from "rxjs";
import { SessionStorageService } from "../services/session-storage.service";
import { SessionStorageKeys } from "../models/constans/session-storage-keys.const";
import { AuthService } from "@services/auth.service";
import { JwtUtils } from "@shared/utils/jwt.utils";

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

    private static readonly AUTH_ENDPOINTS = ['/auth/login', '/auth/refresh', '/auth/logout'];

    private sessionStorageService = inject(SessionStorageService);
    private authService = inject(AuthService);
    private refresh$: Observable<string> | null = null;

    intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
        if (AuthInterceptor.AUTH_ENDPOINTS.some(path => req.url.includes(path))) {
            return next.handle(req);
        }

        const token: string | undefined = this.sessionStorageService.load(SessionStorageKeys.AUTH_TOKEN)?.value;
        const authReq = token ? this.addToken(req, token) : req;

        return next.handle(authReq).pipe(
            catchError((error: HttpErrorResponse) => {
                if (error.status === 401 && token && JwtUtils.isTokenExpired(token)) {
                    return this.refreshAccessToken().pipe(
                        switchMap(newToken => next.handle(this.addToken(req, newToken)))
                    );
                }
                return throwError(() => error);
            })
        );
    }

    private refreshAccessToken(): Observable<string> {
        if (!this.refresh$) {
            const refreshToken = this.sessionStorageService.load(SessionStorageKeys.REFRESH_TOKEN)?.value;
            if (!refreshToken) {
                this.authService.clearSession();
                return throwError(() => new Error('No refresh token'));
            }
            this.refresh$ = this.authService.refresh(refreshToken).pipe(
                tap(response => this.authService.storeTokens(response)),
                map(response => response.accessToken),
                catchError(err => {
                    this.authService.clearSession();
                    return throwError(() => err);
                }),
                finalize(() => this.refresh$ = null),
                shareReplay(1)
            );
        }
        return this.refresh$;
    }

    private addToken(req: HttpRequest<any>, token: string): HttpRequest<any> {
        return req.clone({ headers: req.headers.set('Authorization', `Bearer ${token}`) });
    }
}