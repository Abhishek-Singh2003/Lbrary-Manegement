import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, Page, PageParams } from '../models/api.model';
import { Member, MemberRequest, MemberSearch } from '../models/member.model';

@Injectable({ providedIn: 'root' })
export class MemberService {
  private readonly base = `${environment.apiBase}/members`;

  constructor(private http: HttpClient) {}

  getAll(params: PageParams): Observable<Page<Member>> {
    const p = this.pageParams(params);
    return this.http.get<ApiResponse<Page<Member>>>(this.base, { params: p })
      .pipe(map(r => r.data));
  }

  search(search: MemberSearch, params: PageParams): Observable<Page<Member>> {
    let p = this.pageParams(params);
    if (search.name)   p = p.set('name', search.name);
    if (search.email)  p = p.set('email', search.email);
    if (search.status) p = p.set('status', search.status);
    return this.http.get<ApiResponse<Page<Member>>>(`${this.base}/search`, { params: p })
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<Member> {
    return this.http.get<ApiResponse<Member>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  create(request: MemberRequest): Observable<Member> {
    return this.http.post<ApiResponse<Member>>(this.base, request)
      .pipe(map(r => r.data));
  }

  update(id: number, request: MemberRequest): Observable<Member> {
    return this.http.put<ApiResponse<Member>>(`${this.base}/${id}`, request)
      .pipe(map(r => r.data));
  }

  deactivate(id: number): Observable<Member> {
    return this.http.patch<ApiResponse<Member>>(`${this.base}/${id}/deactivate`, {})
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.base}/${id}`)
      .pipe(map(() => void 0));
  }

  private pageParams(p: PageParams): HttpParams {
    return new HttpParams()
      .set('page', p.page)
      .set('size', p.size)
      .set('sortBy', p.sortBy)
      .set('direction', p.direction);
  }
}
