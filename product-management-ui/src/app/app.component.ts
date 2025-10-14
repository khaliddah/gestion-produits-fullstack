import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthService, UserProfile } from './services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit{
  title = 'product-management-ui';
  isAuthenticated$!: Observable<boolean>;
  currentUser$!: Observable<UserProfile | null>;

  constructor(public authService: AuthService) {}

  ngOnInit() {
    this.isAuthenticated$ = this.authService.isAuthenticated$;
    this.currentUser$ = this.authService.currentUser$;
  }

  onLogout() {
    this.authService.logout().subscribe();
  }
}
