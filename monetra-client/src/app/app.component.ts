import { HttpErrorResponse } from '@angular/common/http';
import { AfterViewChecked, AfterViewInit, Component, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { SessionStorageService } from '@services/session-storage.service';
import { MenuItem } from 'primeng/api';
import { UserDataModel } from './models/user-data.model';
import { JwtUtils } from '@shared/utils/jwt.utils';
import { SessionStorageKeys } from './models/constans/session-storage-keys.const';
import { AuthService } from '@services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  standalone: false
})
export class AppComponent implements OnInit, AfterViewChecked {
  title = 'monetra-client';
  menuItems: MenuItem[] | undefined;
  userData = signal<UserDataModel | null>(null);

  private sessionStorageService = inject(SessionStorageService);
  private translateService = inject(TranslateService);
  private router = inject(Router);
  private userAuthService = inject(AuthService);

  ngOnInit(): void {
    this.refreshTokenAndUserData(true);
    this.toggleDarkMode();
    this.userAuthService.userDataChanges.subscribe((change) => {
      if (change) {
        this.userData.set(this.userAuthService!.userData!);
      }
    });
  }

  ngAfterViewChecked(): void {
    this.menuItems = [
      {
        label: this.translateService.instant('menu.dashboard'),
        icon: 'pi pi-home',
        command: () => {
          this.router.navigate(['/']);
        }
      },
      {
        label: this.translateService.instant('menu.stockCompanies'),
        icon: 'pi pi-building-columns',
        command: () => {
          this.router.navigate(['/stock-companies']);
        }
      },
      {
        label: this.translateService.instant('menu.logout'),
        icon: 'pi pi-power-off',
        command: () => {
          this.logout()
        }
      },
    ];
  }

  toggleDarkMode() {
    document.querySelector('html')?.classList.toggle('my-app-dark');
  }

  private refreshTokenAndUserData(isFirstLoad: boolean): void {
    const accessToken = this.sessionStorageService.load(SessionStorageKeys.AUTH_TOKEN)?.value;
    const refreshToken = this.sessionStorageService.load(SessionStorageKeys.REFRESH_TOKEN)?.value;
    const refreshExp = this.sessionStorageService.load(SessionStorageKeys.REFRESH_TOKEN_EXPIRES_AT)?.value;
    if (!accessToken || !refreshToken || !refreshExp || JwtUtils.isExpiredAt(refreshExp)) {
      this.userAuthService.clearSession();
      return;
    }
    const decoded = JwtUtils.decodeToken(accessToken);
    this.userAuthService.userData = new UserDataModel(decoded.sub, decoded.username);
    this.userData.set(this.userAuthService.userData);
  }

  private logout(): void {
    this.userAuthService.logout().subscribe();
  }
}