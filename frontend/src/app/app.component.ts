import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LoanService, LoanApplicationRequest, LoanDecisionResponse } from './loan.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  form: LoanApplicationRequest = {
    applicantName: '',
    amount: 20000,
    termMonths: 60,
    annualIncome: 90000,
    creditScore: 720,
    existingMonthlyDebt: 300,
    employmentYears: 3,
  };

  result: LoanDecisionResponse | null = null;
  error = '';
  loading = false;

  constructor(private loans: LoanService) {}

  submit(): void {
    this.error = '';
    this.result = null;
    this.loading = true;
    this.loans.apply(this.form).subscribe({
      next: (res) => {
        this.result = res;
        this.loading = false;
      },
      error: (e) => {
        this.error = e?.error?.message ?? 'Request failed';
        this.loading = false;
      },
    });
  }

  decisionClass(): string {
    if (!this.result) return '';
    return this.result.decision.toLowerCase();
  }
}
