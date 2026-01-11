import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div>
      <div style="text-align: center; margin-bottom: 30px;">
        <h1 style="font-size: 3rem; margin: 0;">{{ accountInfo?.balance | currency: 'INR' }}</h1>
        <div style="color: grey; font-size: 0.9rem;">{{ accountInfo?.accountNumber }}</div>
        <div style="margin-top: 10px;"><a (click)="logout()" style="color: red; font-size: 0.8rem;">Exit</a></div>
      </div>

      <div style="display: flex; gap: 5px; margin-bottom: 40px; justify-content: center;">
            <input [(ngModel)]="transferData.targetAccountNumber" placeholder="To Account" style="padding: 10px; width: 120px; border: 1px solid #ccc;">
            <input [(ngModel)]="transferData.amount" type="number" placeholder="Amt" style="padding: 10px; width: 80px; border: 1px solid #ccc;">
            <button (click)="onTransfer()" style="padding: 10px 20px; background: black; color: white; border: none;">Pay</button>
      </div>

      <table style="width: 100%; font-size: 0.9rem; border-top: 1px solid #eee;">
        <thead>
            <tr *ngIf="user?.username === 'admin'" style="text-align: left; color: #999;">
                <th style="padding: 10px 0;">Date</th>
                <th style="padding: 10px 0;">Type</th>
                <th style="padding: 10px 0;">From</th>
                <th style="padding: 10px 0;">To</th>
                <th style="padding: 10px 0; text-align: right;">Amount</th>
            </tr>
        </thead>
        <tbody>
            <tr *ngFor="let tx of history" style="border-bottom: 1px solid #eee;">
               <td style="padding: 10px 0; color: grey;">{{ tx.timestamp | date:'shortDate' }} {{ tx.timestamp | date:'shortTime' }}</td>
               
               <ng-container *ngIf="user?.username === 'admin'; else userView">
                   <td style="padding: 10px 0;">{{ tx.type }}</td>
                   <td style="padding: 10px 0;">{{ tx.sourceAccountNumber }}</td>
                   <td style="padding: 10px 0;">{{ tx.targetAccountNumber }}</td>
                   <td style="padding: 10px 0; text-align: right; font-weight: bold;">
                    {{ tx.amount | currency: 'INR' }}
                   </td>
               </ng-container>

               <ng-template #userView>
                   <td style="padding: 10px 0;">
                    {{ tx.sourceAccountNumber === accountInfo?.accountNumber ? 'To ' + tx.targetAccountNumber : 'From ' + tx.sourceAccountNumber }}
                   </td>
                   <td style="padding: 10px 0; text-align: right; font-weight: bold;" [style.color]="tx.sourceAccountNumber === accountInfo?.accountNumber ? 'black' : 'green'">
                    {{ tx.sourceAccountNumber === accountInfo?.accountNumber ? '-' : '+' }}{{ tx.amount | currency: 'INR' }}
                   </td>
               </ng-template>
            </tr>
        </tbody>
      </table>

      <div style="margin-top: 50px; background: #f9f9f9; padding: 20px;">
        <h4 style="margin: 0 0 10px 0; font-size: 1rem;">Available Accounts (For Testing)</h4>
        <div *ngFor="let acc of allAccounts" style="font-size: 0.8rem; border-bottom: 1px solid #eee; padding: 5px 0;">
            <b>{{acc.username}}</b>: {{acc.accountNumber}}
        </div>
      </div>
    </div>
  `
})
export class DashboardComponent implements OnInit {
  user: any;
  accountInfo: any;
  history: any[] = [];
  allAccounts: any[] = [];
  transferData = { targetAccountNumber: '', amount: null };

  constructor(private api: ApiService, private router: Router) { }

  ngOnInit() {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
      this.router.navigate(['/login']);
      return;
    }
    this.user = JSON.parse(userStr);
    this.refresh();
    this.api.getAllAccounts().subscribe((res: any) => this.allAccounts = res);
  }

  refresh() {
    this.api.getAccountByUserId(this.user.id).subscribe({
      next: (res: any) => {
        this.accountInfo = res;
        this.fetchData(res.accountNumber);
      },
      error: () => alert('Could not fetch account details')
    });
  }

  fetchData(accountNumber: string) {
    if (this.user.username === 'admin') {
      this.api.getAllTransactions().subscribe((res: any) => this.history = res);
    } else {
      this.api.getHistory(accountNumber).subscribe((res: any) => this.history = res);
    }
  }

  onTransfer() {
    if (!this.transferData.amount || !this.transferData.targetAccountNumber) return;
    this.api.transfer({
      sourceAccountNumber: this.accountInfo.accountNumber,
      targetAccountNumber: this.transferData.targetAccountNumber,
      amount: this.transferData.amount
    }).subscribe({
      next: () => {
        alert('Transfer Success');
        this.transferData.amount = null;
        this.transferData.targetAccountNumber = '';
        this.refresh();
      },
      error: (e: any) => alert('Transfer Failed: ' + (e.error?.message || 'Unknown error'))
    });
  }

  logout() {
    localStorage.clear();
    this.router.navigate(['/login']);
  }
}
