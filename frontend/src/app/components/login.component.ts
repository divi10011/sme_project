import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div style="max-width: 300px; margin: auto;">
      <h3 style="text-align: center;">Login</h3>
      <input type="text" [(ngModel)]="username" placeholder="Username" style="width: 100%; padding: 10px; margin-bottom: 10px; box-sizing: border-box;">
      <input type="password" [(ngModel)]="password" placeholder="Password" style="width: 100%; padding: 10px; margin-bottom: 10px; box-sizing: border-box;">
      <button (click)="onLogin()" style="width: 100%; padding: 10px; background: black; color: white; border: none;">GO</button>
      <div style="text-align: center; margin-top: 10px;">
        <a (click)="goToSignup($event)" style="font-size: 0.8rem; color: grey;">Signup</a>
      </div>
    </div>
  `
})
export class LoginComponent {
  username = '';
  password = '';

  constructor(private api: ApiService, private router: Router) { }

  onLogin() {
    this.api.login({ username: this.username, password: this.password }).subscribe({
      next: (res: any) => {
        localStorage.setItem('user', JSON.stringify(res));
        this.router.navigate(['/dashboard']);
      },
      error: (err: any) => {
        console.error(err);
        alert('Login Failed: ' + (err.error?.message || err.statusText || 'Check Console'));
      }
    });
  }

  goToSignup(e: Event) {
    e.preventDefault();
    this.router.navigate(['/signup']);
  }
}
