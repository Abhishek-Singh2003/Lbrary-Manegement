import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, Page, PageParams } from '../models/api.model';
import { Transaction, IssueRequest } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly base = `${environment.apiBase}/transactions`;

  constructor(private http: HttpClient) {}

  getAll(params: PageParams): Observable<Page<Transaction>> {
    return this.http.get<ApiResponse<Page<Transaction>>>(this.base, { params: this.pageParams(params) })
      .pipe(map(r => r.data));
  }

  getByMember(memberId: number, params: PageParams): Observable<Page<Transaction>> {
    return this.http.get<ApiResponse<Page<Transaction>>>(`${this.base}/member/${memberId}`, { params: this.pageParams(params) })
      .pipe(map(r => r.data));
  }

  getByBook(bookId: number, params: PageParams): Observable<Page<Transaction>> {
    return this.http.get<ApiResponse<Page<Transaction>>>(`${this.base}/book/${bookId}`, { params: this.pageParams(params) })
      .pipe(map(r => r.data));
  }

  getOverdue(params: PageParams): Observable<Page<Transaction>> {
    return this.http.get<ApiResponse<Page<Transaction>>>(`${this.base}/overdue`, { params: this.pageParams(params) })
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<Transaction> {
    return this.http.get<ApiResponse<Transaction>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  issue(request: IssueRequest): Observable<Transaction> {
    return this.http.post<ApiResponse<Transaction>>(`${this.base}/issue`, request)
      .pipe(map(r => r.data));
  }

  return(transactionId: number): Observable<Transaction> {
    return this.http.patch<ApiResponse<Transaction>>(`${this.base}/${transactionId}/return`, {})
      .pipe(map(r => r.data));
  }

  markOverdue(): Observable<number> {
    return this.http.patch<ApiResponse<number>>(`${this.base}/mark-overdue`, {})
      .pipe(map(r => r.data));
  }

  private pageParams(p: PageParams): HttpParams {
    return new HttpParams()
      .set('page', p.page)
      .set('size', p.size)
      .set('sortBy', p.sortBy)
      .set('direction', p.direction);
  }
}
