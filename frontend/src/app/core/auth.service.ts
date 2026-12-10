import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, catchError, finalize, map, of, shareReplay, tap, throwError } from 'rxjs';

export interface Account {
  id: string;
  email: string;
  displayName: string;
}

interface TokenResponse {
  tokenType: 'Bearer';
  accessToken: string;
  expiresIn: number;
  account: Account;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/auth';
  private readonly accountKey = 'mingled.account';
  private accessTokenValue: string | null = null;
  private refreshRequest?: Observable<string>;

  readonly account = signal<Account | null>(this.readAccount());

  accessToken(): string | null {
    return this.accessTokenValue;
  }

  signIn(email: string, password: string): Observable<Account> {
    return this.http
      .post<TokenResponse>(`${this.baseUrl}/signin`, { email, password }, { withCredentials: true })
      .pipe(map((response) => this.accept(response)));
  }

  signUp(email: string, password: string, displayName: string): Observable<Account> {
    return this.http
      .post<TokenResponse>(`${this.baseUrl}/signup`, { email, password, displayName }, { withCredentials: true })
      .pipe(map((response) => this.accept(response)));
  }

  refreshAccessToken(): Observable<string> {
    if (this.refreshRequest) return this.refreshRequest;
    if (!this.account()) {
      this.clearSession();
      return throwError(() => new Error('Your session has expired. Sign in again.'));
    }

    this.refreshRequest = this.http
      .post<TokenResponse>(`${this.baseUrl}/refresh`, null, { withCredentials: true })
      .pipe(
        tap((response) => this.accept(response)),
        map((response) => response.accessToken),
        catchError((error: unknown) => {
          this.clearSession();
          return throwError(() => error);
        }),
        finalize(() => (this.refreshRequest = undefined)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    return this.refreshRequest;
  }

  signOut(): Observable<void> {
    return this.http
      .post<void>(`${this.baseUrl}/signout`, null, { withCredentials: true })
      .pipe(
        catchError(() => of(undefined)),
        finalize(() => this.clearSession()),
      );
  }

  clearSession(): void {
    this.accessTokenValue = null;
    try {
      sessionStorage.removeItem(this.accountKey);
    } catch {
      // Session state is still cleared in memory.
    }
    this.account.set(null);
  }

  private accept(response: TokenResponse): Account {
    this.accessTokenValue = response.accessToken;
    try {
      sessionStorage.setItem(this.accountKey, JSON.stringify(response.account));
    } catch {
      // The current tab remains signed in even when storage is unavailable.
    }
    this.account.set(response.account);
    return response.account;
  }

  private readAccount(): Account | null {
    try {
      const raw = sessionStorage.getItem(this.accountKey);
      if (!raw) return null;
      const account = JSON.parse(raw) as Account;
      return account?.id && account.email && account.displayName ? account : null;
    } catch {
      return null;
    }
  }
}
