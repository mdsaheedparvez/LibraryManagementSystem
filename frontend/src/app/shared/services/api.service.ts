import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '@environments/environment';
import { ApiResponse, PagedResponse, Book, BookIssue, User, Author, Category, Publisher, DashboardData } from '@shared/models/api.types';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private http = inject(HttpClient);
  private baseUrl = environment.apiUrl;

  // ============================================================
  // BOOKS API
  // ============================================================
  getBooks(page = 0, size = 10, sortBy = 'createdAt', sortDir = 'desc'): Observable<PagedResponse<Book>> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy)
      .set('sortDir', sortDir);
    return this.http.get<ApiResponse<PagedResponse<Book>>>(`${this.baseUrl}/api/books`, { params })
      .pipe(map(r => r.data));
  }

  getBook(id: number): Observable<Book> {
    return this.http.get<ApiResponse<Book>>(`${this.baseUrl}/api/books/${id}`)
      .pipe(map(r => r.data));
  }

  searchBooks(query: string, page = 0, size = 10): Observable<PagedResponse<Book>> {
    const params = new HttpParams().set('query', query).set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<Book>>>(`${this.baseUrl}/api/books/search`, { params })
      .pipe(map(r => r.data));
  }

  createBook(formData: FormData): Observable<Book> {
    return this.http.post<ApiResponse<Book>>(`${this.baseUrl}/api/books`, formData)
      .pipe(map(r => r.data));
  }

  updateBook(id: number, formData: FormData): Observable<Book> {
    return this.http.put<ApiResponse<Book>>(`${this.baseUrl}/api/books/${id}`, formData)
      .pipe(map(r => r.data));
  }

  deleteBook(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/api/books/${id}`)
      .pipe(map(() => undefined));
  }

  getSuggestions(query: string): Observable<string[]> {
    const params = new HttpParams().set('query', query);
    return this.http.get<ApiResponse<string[]>>(`${this.baseUrl}/api/books/suggestions`, { params })
      .pipe(map(r => r.data));
  }

  // ============================================================
  // AUTHORS API
  // ============================================================
  getAuthors(page = 0, size = 10): Observable<PagedResponse<Author>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<Author>>>(`${this.baseUrl}/api/authors`, { params })
      .pipe(map(r => r.data));
  }

  getAllAuthors(): Observable<Author[]> {
    return this.http.get<ApiResponse<Author[]>>(`${this.baseUrl}/api/authors/all`)
      .pipe(map(r => r.data));
  }

  getAuthor(id: number): Observable<Author> {
    return this.http.get<ApiResponse<Author>>(`${this.baseUrl}/api/authors/${id}`)
      .pipe(map(r => r.data));
  }

  createAuthor(author: Partial<Author>): Observable<Author> {
    return this.http.post<ApiResponse<Author>>(`${this.baseUrl}/api/authors`, author)
      .pipe(map(r => r.data));
  }

  updateAuthor(id: number, author: Partial<Author>): Observable<Author> {
    return this.http.put<ApiResponse<Author>>(`${this.baseUrl}/api/authors/${id}`, author)
      .pipe(map(r => r.data));
  }

  deleteAuthor(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/api/authors/${id}`)
      .pipe(map(() => undefined));
  }

  // ============================================================
  // CATEGORIES API
  // ============================================================
  getCategories(page = 0, size = 10): Observable<PagedResponse<Category>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<Category>>>(`${this.baseUrl}/api/categories`, { params })
      .pipe(map(r => r.data));
  }

  getAllCategories(): Observable<Category[]> {
    return this.http.get<ApiResponse<Category[]>>(`${this.baseUrl}/api/categories/all`)
      .pipe(map(r => r.data));
  }

  getCategory(id: number): Observable<Category> {
    return this.http.get<ApiResponse<Category>>(`${this.baseUrl}/api/categories/${id}`)
      .pipe(map(r => r.data));
  }

  createCategory(category: Partial<Category>): Observable<Category> {
    return this.http.post<ApiResponse<Category>>(`${this.baseUrl}/api/categories`, category)
      .pipe(map(r => r.data));
  }

  updateCategory(id: number, category: Partial<Category>): Observable<Category> {
    return this.http.put<ApiResponse<Category>>(`${this.baseUrl}/api/categories/${id}`, category)
      .pipe(map(r => r.data));
  }

  deleteCategory(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/api/categories/${id}`)
      .pipe(map(() => undefined));
  }

  // ============================================================
  // PUBLISHERS API
  // ============================================================
  getPublishers(page = 0, size = 10): Observable<PagedResponse<Publisher>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<Publisher>>>(`${this.baseUrl}/api/publishers`, { params })
      .pipe(map(r => r.data));
  }

  getAllPublishers(): Observable<Publisher[]> {
    return this.http.get<ApiResponse<Publisher[]>>(`${this.baseUrl}/api/publishers/all`)
      .pipe(map(r => r.data));
  }

  createPublisher(publisher: Partial<Publisher>): Observable<Publisher> {
    return this.http.post<ApiResponse<Publisher>>(`${this.baseUrl}/api/publishers`, publisher)
      .pipe(map(r => r.data));
  }

  updatePublisher(id: number, publisher: Partial<Publisher>): Observable<Publisher> {
    return this.http.put<ApiResponse<Publisher>>(`${this.baseUrl}/api/publishers/${id}`, publisher)
      .pipe(map(r => r.data));
  }

  deletePublisher(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/api/publishers/${id}`)
      .pipe(map(() => undefined));
  }

  // ============================================================
  // DASHBOARD API
  // ============================================================
  getDashboard(): Observable<DashboardData> {
    return this.http.get<ApiResponse<DashboardData>>(`${this.baseUrl}/api/dashboard`)
      .pipe(map(r => r.data));
  }

  // ============================================================
  // BOOK ISSUES API
  // ============================================================
  getIssues(page = 0, size = 10): Observable<PagedResponse<BookIssue>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<BookIssue>>>(`${this.baseUrl}/api/issue`, { params })
      .pipe(map(r => r.data));
  }

  issueBook(request: { bookId: number; studentId: number; notes?: string }): Observable<BookIssue> {
    return this.http.post<ApiResponse<BookIssue>>(`${this.baseUrl}/api/issue`, request)
      .pipe(map(r => r.data));
  }

  returnBook(issueId: number): Observable<BookIssue> {
    return this.http.post<ApiResponse<BookIssue>>(`${this.baseUrl}/api/issue/return/${issueId}`, {})
      .pipe(map(r => r.data));
  }

  renewBook(issueId: number): Observable<BookIssue> {
    return this.http.post<ApiResponse<BookIssue>>(`${this.baseUrl}/api/issue/renew/${issueId}`, {})
      .pipe(map(r => r.data));
  }

  // ============================================================
  // USERS API
  // ============================================================
  getUsers(page = 0, size = 10): Observable<PagedResponse<User>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<ApiResponse<PagedResponse<User>>>(`${this.baseUrl}/api/users`, { params })
      .pipe(map(r => r.data));
  }

  getUser(id: number): Observable<User> {
    return this.http.get<ApiResponse<User>>(`${this.baseUrl}/api/users/${id}`)
      .pipe(map(r => r.data));
  }

  createUser(user: any): Observable<User> {
    return this.http.post<ApiResponse<User>>(`${this.baseUrl}/api/users`, user)
      .pipe(map(r => r.data));
  }

  updateUser(id: number, user: any): Observable<User> {
    return this.http.put<ApiResponse<User>>(`${this.baseUrl}/api/users/${id}`, user)
      .pipe(map(r => r.data));
  }

  deleteUser(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/api/users/${id}`)
      .pipe(map(() => undefined));
  }

  // ============================================================
  // RESERVATIONS API
  // ============================================================
  createReservation(request: { bookId: number; userId: number }): Observable<any> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/api/reservations`, request)
      .pipe(map(r => r.data));
  }

  cancelReservation(id: number): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/api/reservations/cancel/${id}`, {})
      .pipe(map(() => undefined));
  }
}
