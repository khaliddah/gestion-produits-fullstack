import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from 'src/app/services/auth.service';
import { NotificationService } from 'src/app/services/notification.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  // On déclare la propriété pour le formulaire
  loginForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private notificationService: NotificationService
  ) {}


  ngOnInit(): void {
    this.loginForm = this.fb.group({
      // On pré-remplit les champs pour faciliter les tests
      username: ['admin', Validators.required],
      password: ['1234', Validators.required]
    });
  }


  onLogin(): void {
    if (this.loginForm.invalid) {
      return;
    }

    const { username, password } = this.loginForm.value;
    
    this.authService.login(username, password).subscribe(success => {
      if (!success) {
        this.notificationService.showError('Nom d\'utilisateur ou mot de passe incorrect.');
      }
    });
  }
}
