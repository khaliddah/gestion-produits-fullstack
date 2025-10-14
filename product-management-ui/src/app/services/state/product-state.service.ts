import { Injectable } from '@angular/core';
import { BehaviorSubject, catchError, Observable, tap, throwError } from 'rxjs';
import { Page } from 'src/app/models/page';
import { Product } from 'src/app/models/product';
import { ProductApiService } from '../api/product-api.service';
import { NotificationService } from '../notification.service';

@Injectable({
  providedIn: 'root'
})
export class ProductStateService {

  private readonly _productPage$ = new BehaviorSubject<Page<Product> | null>(null);
  public readonly productPage$: Observable<Page<Product> | null> = this._productPage$.asObservable();
  
  private currentPage = 0;
  private currentSize = 5;
  private currentKeyword = '';

  constructor(
    private apiService: ProductApiService,
    private notificationService: NotificationService
  ) {}

  loadProducts(page = 0, size = 5,keyword = ''): void { 
    this.currentPage = page;
    this.currentSize = size;
    this.currentKeyword = keyword;
    this.apiService.getProducts(page, size, keyword).pipe(
      tap(productPage => this._productPage$.next(productPage)),
      catchError(err => this.handleError(err, 'le chargement des produits'))
    ).subscribe();
  }

  createProduct(formData: FormData): void {
    this.apiService.createProduct(formData).pipe(
      tap(() => {
        const currentPage = this._productPage$.getValue();
        this.loadProducts(this.currentPage, this.currentSize, this.currentKeyword);
        this.notificationService.showSuccess('Produit créé avec succès !');
      }),
      catchError(err => this.handleError(err, 'la création du produit'))
    ).subscribe();
  }

  updateProduct(id: number, formData: FormData): void {
     this.apiService.updateProduct(id, formData).pipe(
      tap(() => {
        const currentPage = this._productPage$.getValue();
        this.loadProducts(this.currentPage, this.currentSize, this.currentKeyword);
        this.notificationService.showSuccess('Produit mis à jour avec succès !');
      }),
      catchError(err => this.handleError(err, 'la mise à jour du produit'))
    ).subscribe();
  }

  deleteProduct(id: number): void {
    this.apiService.deleteProduct(id).pipe(
      tap(() => {
        const currentPageState = this._productPage$.getValue();
        let pageToLoad = this.currentPage;
        if (currentPageState && currentPageState.content.length === 1 && currentPageState.number > 0) {
          pageToLoad = currentPageState.number - 1;
        }
        this.loadProducts(pageToLoad, this.currentSize, this.currentKeyword);
        this.notificationService.showSuccess('Produit supprimé avec succès !');
      }),
      catchError(err => this.handleError(err, 'la suppression du produit'))
    ).subscribe();
  }

  private handleError(error: any, action: string): Observable<never> {
    const serverErrorMessage = this.extractServerErrorMessage(error);
    const displayMessage = serverErrorMessage || `Échec de ${action}. Vérifiez votre connexion.`;
    this.notificationService.showError(displayMessage);
    return throwError(() => new Error(displayMessage));
  }

  private extractServerErrorMessage(error: any): string | null {
    if (error.error && typeof error.error === 'object') {
        const errorKeys = Object.keys(error.error);
        if (errorKeys.length > 0) {
            return error.error[errorKeys[0]];
        }
    }
    if(error.error && typeof error.error === 'string') {
      return error.error;
    }
    return null;
  }
  
}
