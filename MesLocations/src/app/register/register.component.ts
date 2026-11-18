import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { User } from '../model/user.model';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './register.component.html',
})
export class RegisterComponent {
  user = new User();
  confirmPassword = '';
  err = '';
  loading = false;

  constructor(
    private authService: AuthService,
    private router: Router,
  ) {}

  onRegister() {
    if (!this.user.username || !this.user.password) {
      this.err = 'Nom utilisateur et mot de passe sont obligatoires.';
      return;
    }
    if (this.user.password != this.confirmPassword) {
      this.err = 'Le mot de passe confirmé ne correspond pas.';
      return;
    }

    this.loading = true;
    this.err = '';

    this.authService.registerUser(this.user).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/login']);
      },
      error: (err: any) => {
        this.loading = false;
        this.err = err.error?.message ?? "Impossible de créer le compte.";
      },
    });
  }
}
