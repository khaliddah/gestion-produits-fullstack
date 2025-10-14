import { Component, OnInit } from '@angular/core';
import { debounceTime, distinctUntilChanged, Observable, Subject, Subscription, takeUntil } from 'rxjs';
import { Page } from '../models/page';
import { Product } from '../models/product';
import { ProductStateService } from '../services/state/product-state.service';
import { FormControl } from '@angular/forms';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-product-dashboard',
  templateUrl: './product-dashboard.component.html',
  styleUrls: ['./product-dashboard.component.css']
})
export class ProductDashboardComponent implements OnInit{
  productPage$!: Observable<Page<Product> | null>;
  
  isFormModalOpen = false;
  productToEdit: Product | null = null;
  productToDelete: Product | null = null; 
  public searchKeyword: string = '';
  isAdmin$!: Observable<boolean>;

  public searchControl = new FormControl('');
  private searchSubscription!: Subscription;
  private destroy$ = new Subject<void>();

  constructor(private stateService: ProductStateService,
    private authService: AuthService) {}

  ngOnInit(): void {
    this.isAdmin$ = this.authService.isAdmin$;
    this.productPage$ = this.stateService.productPage$;
    this.stateService.loadProducts();
    this.searchControl.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged(), 
      takeUntil(this.destroy$)
    ).subscribe(keyword => {
      this.stateService.loadProducts(0, 5, keyword || '');
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onSearch(): void {
    this.stateService.loadProducts(0, 5, this.searchKeyword);
  }

  onClearSearch(): void {
    this.searchControl.setValue('');
  }

  openCreateForm(): void {
    this.productToEdit = null; // On s'assure qu'aucun produit n'est en cours d'édition
    this.isFormModalOpen = true;
  }

  openEditForm(product: Product): void {
    this.productToEdit = product;
    this.isFormModalOpen = true;
  }

  closeFormModal(): void {
    this.isFormModalOpen = false;
    this.productToEdit = null;
  }

  onDelete(product: Product): void {
    this.productToDelete = product;
  }

  cancelDelete(): void {
    this.productToDelete = null;
  }

  confirmDelete(): void {
    if (this.productToDelete) {
      this.stateService.deleteProduct(this.productToDelete.id);
      this.productToDelete = null; // Ferme le modal en réinitialisant la variable
    }
  }

  onPageChange(page: number): void {
    this.stateService.loadProducts(page);
  }
}
