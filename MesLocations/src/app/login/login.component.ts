import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { User } from '../model/user.model';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  user = new User();
  erreur = 0;
  message = 'Login ou mot de passe erronés.';

  constructor(
    private authService: AuthService,
    private router: Router,
  ) {}

  onLoggedin() {
    this.authService.login(this.user).subscribe({
      next: (data) => {
        const jwToken = data.headers.get('Authorization')!;
        this.authService.saveToken(jwToken);
        this.router.navigate(['/voitures']);
      },
      error: () => {
        this.erreur = 1;
      },
    });
  }
}
