import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div style="max-width: 300px; margin: auto;">
      <h3 style="text-align: center;">Signup</h3>
      <input placeholder="Username" [(ngModel)]="data.username" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      <input type="password" placeholder="Password" [(ngModel)]="data.password" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      <input placeholder="Name" [(ngModel)]="data.fullName" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      <input placeholder="Email" [(ngModel)]="data.email" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      <input placeholder="Phone" [(ngModel)]="data.phoneNumber" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      <input placeholder="Address" [(ngModel)]="data.address" style="display: block; width: 100%; padding: 8px; margin-bottom: 8px; box-sizing: border-box;">
      
      <button (click)="onSignup()" style="width: 100%; padding: 10px; background: black; color: white; border: none;">Create</button>
      <div style="text-align: center; margin-top: 10px;">
        <a (click)="goToLogin($event)" style="font-size: 0.8rem; color: grey;">Login</a>
      </div>
    </div>
  `
})
export class SignupComponent {
  data = { username: '', password: '', fullName: '', email: '', phoneNumber: '', address: '' };

  constructor(private api: ApiService, private router: Router) { }

  onSignup() {
    this.api.register(this.data).subscribe({
      next: (res: any) => {
        alert('Registered Successfully!');
        this.router.navigate(['/login']);
      },
      error: (err: any) => {
        console.error(err);
        alert('Registration Failed: ' + (err.error?.message || err.statusText || 'Unknown Error'));
      }
    });
  }

  goToLogin(e: Event) {
    e.preventDefault();
    this.router.navigate(['/login']);
  }
}
