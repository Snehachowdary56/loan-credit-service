import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export interface LoanApplicationRequest {
  applicantName: string;
  amount: number;
  termMonths: number;
  annualIncome: number;
  creditScore: number;
  existingMonthlyDebt: number;
  employmentYears: number;
}

export interface LoanDecisionResponse {
  id: number;
  applicantName: string;
  amount: number;
  termMonths: number;
  decision: 'APPROVE' | 'REFER' | 'DECLINE';
  apr: number;
  estimatedMonthlyPayment: number;
  debtToIncomeRatio: number;
  reasons: string[];
  createdAt: string;
}

/** Calls the loan-credit-service REST API. */
@Injectable({ providedIn: 'root' })
export class LoanService {
  private readonly base = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  apply(request: LoanApplicationRequest): Observable<LoanDecisionResponse> {
    return this.http.post<LoanDecisionResponse>(`${this.base}/api/v1/loan-applications`, request);
  }
}
