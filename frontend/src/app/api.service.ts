import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export interface Account {
  id: number;
  accountNumber: string;
  ownerName: string;
  currency: string;
  balance: number;
}

export interface Payment {
  id: number;
  fromAccount: string;
  toAccount: string;
  amount: number;
  currency: string;
  reference: string;
  status: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  roles: string[];
}

/**
 * Talks to the digital-banking-service REST + GraphQL API, attaching the JWT
 * obtained at login to every secured request.
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = environment.apiBaseUrl;
  private token: string | null = null;

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/api/v1/auth/login`, { username, password });
  }

  setToken(token: string): void {
    this.token = token;
  }

  private authHeaders(): HttpHeaders {
    return new HttpHeaders({ Authorization: `Bearer ${this.token ?? ''}` });
  }

  getAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.base}/api/v1/accounts`, { headers: this.authHeaders() });
  }

  getPayments(): Observable<Payment[]> {
    return this.http.get<Payment[]>(`${this.base}/api/v1/payments`, { headers: this.authHeaders() });
  }

  transfer(fromAccount: string, toAccount: string, amount: number, reference: string): Observable<Payment> {
    return this.http.post<Payment>(
      `${this.base}/api/v1/payments`,
      { fromAccount, toAccount, amount, reference },
      { headers: this.authHeaders() },
    );
  }

  /** Example GraphQL query against the same backend. */
  accountsViaGraphQL(): Observable<{ data: { accounts: Partial<Account>[] } }> {
    const body = { query: '{ accounts { accountNumber ownerName balance } }' };
    return this.http.post<{ data: { accounts: Partial<Account>[] } }>(
      `${this.base}/graphql`,
      body,
      { headers: this.authHeaders() },
    );
  }
}
