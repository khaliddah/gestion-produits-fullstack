import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, catchError, map, Observable, of, switchMap, tap } from 'rxjs';

export interface UserProfile {
  username: string;
  roles: string[];
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private _currentUser$ = new BehaviorSubject<UserProfile | null>(null);
  public currentUser$ = this._currentUser$.asObservable();

  public isAdmin$: Observable<boolean> = this.currentUser$.pipe(
    map(user => user ? user.roles.includes('ROLE_ADMIN') : false)
  );
  
  public isAuthenticated$: Observable<boolean> = this.currentUser$.pipe(map(user => !!user));

  constructor(private http: HttpClient) {
    this.checkAuthenticationStatus().subscribe();
  }

  checkAuthenticationStatus(): Observable<boolean> {
    return this.http.get<UserProfile>('/api/auth/profile', { withCredentials: true }).pipe(
      tap(user => this._currentUser$.next(user)),
      map(() => true),
      catchError(() => {
        this._currentUser$.next(null);
        return of(false);
      })
    );
  }
  
  login(username: string, password: string): Observable<boolean> {
    const payload = new URLSearchParams();
    payload.set('username', username);
    payload.set('password', password);

    return this.http.post('/login', payload.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      withCredentials: true
    }).pipe(
      switchMap(() => this.checkAuthenticationStatus()),
      catchError(() => {
        return of(false);
      })
    );
  }

  logout(): Observable<any> {
    return this.http.post('/logout', {}).pipe(
      tap(() => this._currentUser$.next(null))
    );
  }

}
