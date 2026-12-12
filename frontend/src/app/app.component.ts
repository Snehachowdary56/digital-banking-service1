import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Account, Payment } from './api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  title = 'Digital Banking';

  loggedIn = false;
  username = 'demo';
  password = 'demo123';
  loginError = '';

  accounts: Account[] = [];
  payments: Payment[] = [];

  transferForm = { fromAccount: '', toAccount: '', amount: 0, reference: '' };
  message = '';
  messageOk = false;

  constructor(private api: ApiService) {}

  login(): void {
    this.loginError = '';
    this.api.login(this.username, this.password).subscribe({
      next: (res) => {
        this.api.setToken(res.token);
        this.loggedIn = true;
        this.loadData();
      },
      error: () => (this.loginError = 'Invalid username or password.'),
    });
  }

  logout(): void {
    this.loggedIn = false;
    this.accounts = [];
    this.payments = [];
    this.message = '';
  }

  loadData(): void {
    this.api.getAccounts().subscribe((a) => (this.accounts = a));
    this.api.getPayments().subscribe((p) => (this.payments = p));
  }

  submitTransfer(): void {
    this.message = '';
    const f = this.transferForm;
    this.api.transfer(f.fromAccount, f.toAccount, Number(f.amount), f.reference).subscribe({
      next: () => {
        this.messageOk = true;
        this.message = 'Transfer completed.';
        this.transferForm = { fromAccount: '', toAccount: '', amount: 0, reference: '' };
        this.loadData();
      },
      error: (e) => {
        this.messageOk = false;
        this.message = 'Transfer failed: ' + (e?.error?.message ?? 'unknown error');
      },
    });
  }
}
