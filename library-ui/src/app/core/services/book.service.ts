import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, Page, PageParams } from '../models/api.model';
import { Book, BookRequest, BookSearch } from '../models/book.model';

@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly base = `${environment.apiBase}/books`;

  constructor(private http: HttpClient) {}

  getAll(params: PageParams): Observable<Page<Book>> {
    const p = this.pageParams(params);
    return this.http.get<ApiResponse<Page<Book>>>(this.base, { params: p })
      .pipe(map(r => r.data));
  }

  search(search: BookSearch, params: PageParams): Observable<Page<Book>> {
    let p = this.pageParams(params);
    if (search.title)    p = p.set('title', search.title);
    if (search.author)   p = p.set('author', search.author);
    if (search.isbn)     p = p.set('isbn', search.isbn);
    if (search.category) p = p.set('category', search.category);
    return this.http.get<ApiResponse<Page<Book>>>(`${this.base}/search`, { params: p })
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<Book> {
    return this.http.get<ApiResponse<Book>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  create(request: BookRequest): Observable<Book> {
    return this.http.post<ApiResponse<Book>>(this.base, request)
      .pipe(map(r => r.data));
  }

  update(id: number, request: BookRequest): Observable<Book> {
    return this.http.put<ApiResponse<Book>>(`${this.base}/${id}`, request)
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
