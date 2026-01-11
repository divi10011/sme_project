import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class ApiService {
    private baseUrl = 'http://localhost:8080/api';

    constructor(private http: HttpClient) { }

    // Auth
    register(data: any): Observable<any> {
        return this.http.post(`${this.baseUrl}/auth/register`, data);
    }

    login(data: any): Observable<any> {
        return this.http.post(`${this.baseUrl}/auth/login`, data);
    }

    // Banking
    getAccountByUserId(userId: number): Observable<any> {
        return this.http.get(`${this.baseUrl}/banking/user/${userId}/account`);
    }

    getBalance(accountNumber: string): Observable<any> {
        return this.http.get(`${this.baseUrl}/banking/balance/${accountNumber}`);
    }

    getHistory(accountNumber: string): Observable<any> {
        return this.http.get(`${this.baseUrl}/banking/history/${accountNumber}`);
    }

    transfer(data: any): Observable<any> {
        return this.http.post(`${this.baseUrl}/banking/transfer`, data);
    }

    getAllAccounts(): Observable<any> {
        return this.http.get(`${this.baseUrl}/banking/all`);
    }

    getAllTransactions(): Observable<any> {
        return this.http.get(`${this.baseUrl}/banking/transactions/all`);
    }
}
