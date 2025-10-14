import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from 'src/app/models/page';
import { Product } from 'src/app/models/product';

@Injectable({
  providedIn: 'root'
})
export class ProductApiService {
  private apiUrl = 'http://localhost:8081/api/produits';

  constructor(private http: HttpClient) { }

  getProducts(page: number, size: number, keyword: string): Observable<Page<Product>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', 'creationDate,desc');

    if (keyword && keyword.trim().length > 0) {
      params = params.set('keyword', keyword);
    }

    return this.http.get<Page<Product>>(this.apiUrl, { params ,withCredentials: true});
  }

  createProduct(formData: FormData): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, formData,{withCredentials: true});
  }

  updateProduct(id: number, formData: FormData): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, formData,{withCredentials: true});
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`,{withCredentials: true});
  }

}
