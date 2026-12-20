import { inject, Injectable } from "@angular/core";
import { UserDataModel } from "../models/user-data.model";
import { HttpClient } from "@angular/common/http";
import { UserLoginModel } from "../models/user-login.model";
import { TokenResponse } from "../models/auth/token-pair.model";
import { BehaviorSubject, catchError, finalize, map, Observable, of, tap } from "rxjs";
import { SERVER_URL } from "@config/url.const";
import { JwtUtils } from "@shared/utils/jwt.utils";
import { SessionStorageService } from "./session-storage.service";
import { Router } from "@angular/router";
import { SessionStorageKeys } from "../models/constans/session-storage-keys.const";
import { StorageModel } from "../models/storage.model";

@Injectable({ providedIn: 'root' })
export class AuthService {

  userDataChanges: BehaviorSubject<string> = new BehaviorSubject<string>('');

  private httpClient = inject(HttpClient);
  private resourceUrl = SERVER_URL + 'auth';
  private _userData: UserDataModel | null = null;

  private sessionStorageService = inject(SessionStorageService);
  private router = inject(Router);

  get userData(): UserDataModel | null {
    return this._userData;
  }

  set userData(value: UserDataModel | null) {
    this._userData = value;
  }

  login(userLogin: UserLoginModel): Observable<TokenResponse> {
    return this.httpClient.post<TokenResponse>(this.resourceUrl + '/login', userLogin).pipe(
      tap(response => {
        this.storeTokens(response);
        const decoded = JwtUtils.decodeToken(response.accessToken);
        this.userData = new UserDataModel(decoded.sub, decoded.username);
        this.activeUserDatChange(this.userData.userId);
      }));
  }

  refresh(refreshToken: string): Observable<TokenResponse> {
    return this.httpClient.post<TokenResponse>(this.resourceUrl + '/refresh', { refreshToken });
  }

  logout(): Observable<void> {
    const refreshToken = this.sessionStorageService.load(SessionStorageKeys.REFRESH_TOKEN)?.value;
    const request$ = refreshToken
      ? this.httpClient.post<void>(this.resourceUrl + '/logout', { refreshToken })
      : of(undefined);
    return request$.pipe(
      catchError(() => of(undefined)),   // błąd serwera nie blokuje lokalnego wylogowania
      finalize(() => this.clearSession())
    );
  }

  storeTokens(response: TokenResponse): void {
    this.sessionStorageService.save(new StorageModel(SessionStorageKeys.AUTH_TOKEN, response.accessToken));
    this.sessionStorageService.save(new StorageModel(SessionStorageKeys.ACCESS_TOKEN_EXPIRES_AT, response.accessTokenExpiresAt));
    this.sessionStorageService.save(new StorageModel(SessionStorageKeys.REFRESH_TOKEN, response.refreshToken));
    this.sessionStorageService.save(new StorageModel(SessionStorageKeys.REFRESH_TOKEN_EXPIRES_AT, response.refreshTokenExpiresAt));
  }

  clearSession(): void {
    [
      SessionStorageKeys.AUTH_TOKEN,
      SessionStorageKeys.ACCESS_TOKEN_EXPIRES_AT,
      SessionStorageKeys.REFRESH_TOKEN,
      SessionStorageKeys.REFRESH_TOKEN_EXPIRES_AT
    ].forEach(key => this.sessionStorageService.remove(key));
    this.userData = null;
    this.activeUserDatChange('LOGOUT_DATA_CHANGED');
    this.router.navigate(['/login']);
  }

  activeUserDatChange(key: string): void {
    this.userDataChanges.next(key);
  }
} 