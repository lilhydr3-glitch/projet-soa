import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

import { User } from '../model/user.model';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  public loggedUser!: string;
  public isloggedIn: Boolean = false;
  public roles!: string[];

  // URL relative : le proxy Angular (developpement) ou nginx (conteneur) route /users.
  apiURL: string = '/users';
  token!: string;

  constructor(private router: Router, private http: HttpClient) {
    this.loadToken();
  }

  login(user: User) {
    return this.http.post<User>(this.apiURL + '/login', user, {
      observe: 'response',
      responseType: 'text' as 'json',
    });
  }

  getToken(): string {
    return this.token;
  }

  saveToken(jwt: string) {
    // Le backend renvoie "Bearer xxx" : on ne garde que le token.
    const token = jwt && jwt.startsWith('Bearer ') ? jwt.substring(7) : jwt;
    localStorage.setItem('jwt', token);
    this.token = token;
    this.isloggedIn = true;
    this.decodeJWT();
  }

  /** Lecture du token JWT : recupere le nom et les roles. */
  decodeJWT() {
    if (this.token == undefined) return;

    const partie = this.token.split('.')[1];
    const base64 = partie.replace(/-/g, '+').replace(/_/g, '/');
    const complet = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const payload = JSON.parse(
      new TextDecoder().decode(Uint8Array.from(atob(complet), (c) => c.charCodeAt(0))),
    );

    this.roles = payload.roles ?? [];
    this.loggedUser = payload.sub ?? '';
    this.isloggedIn = true;
  }

  loadToken() {
    const jwt = localStorage.getItem('jwt');
    if (jwt) {
      this.token = jwt;
      this.decodeJWT();
    }
  }

  logout() {
    this.loggedUser = undefined!;
    this.roles = undefined!;
    this.token = undefined!;
    this.isloggedIn = false;
    localStorage.removeItem('jwt');
    this.router.navigate(['/login']);
  }

  isAdmin(): Boolean {
    if (!this.roles) return false;
    return this.roles.indexOf('ADMIN') > -1;
  }

  registerUser(user: User) {
    return this.http.post<User>(this.apiURL + '/register', user, {
      observe: 'response',
    });
  }
}
