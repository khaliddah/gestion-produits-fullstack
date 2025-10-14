import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Categorie, Product } from '../models/product';
import { ProductStateService } from '../services/state/product-state.service';

@Component({
  selector: 'app-product-form',
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.css']
})
export class ProductFormComponent implements OnInit, OnChanges{
  @Input() productToEdit: Product | null = null;
  @Output() formClosed = new EventEmitter<void>();

  productForm!: FormGroup;
  selectedFile: File | null = null;
  isEditMode = false;
  
  categories: Categorie[] = [Categorie.INFORMATIQUE, Categorie.VEHICULE, Categorie.ALIMENTAIRE];
  CategorieEnum = Categorie;

  constructor(
    private fb: FormBuilder,
    private stateService: ProductStateService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.onCategoryChange();
    
    if (this.productToEdit) {
      this.isEditMode = true;
      this.productForm.patchValue(this.productToEdit);
    } else {
      this.isEditMode = false;
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.productForm && changes['productToEdit'] && !changes['productToEdit'].firstChange) {
      if (this.productToEdit) {
        this.isEditMode = true;
        this.productForm.patchValue(this.productToEdit);
      } else {
        this.isEditMode = false;
        this.productForm.reset();
        this.productForm.get('categorie')?.setValue(null);
      }
    }
  }

  private initForm(): void {
    this.productForm = this.fb.group({
      nom: ['', Validators.required],
      prix: ['', [Validators.required, Validators.min(0.01)]],
      categorie: [null, Validators.required],
      reference: [''],
      matricule: [''],
      dateExpiration: [''],
    });
  }

  private onCategoryChange(): void {
    this.productForm.get('categorie')?.valueChanges.subscribe(cat => {
      const { reference, matricule, dateExpiration } = this.productForm.controls;
      
      [reference, matricule, dateExpiration].forEach(ctrl => {
        ctrl.clearValidators();
        ctrl.setValue('');
      });

      if (cat === Categorie.INFORMATIQUE) {
        reference.setValidators([Validators.required]);
      } else if (cat === Categorie.VEHICULE) {
        matricule.setValidators([Validators.required]);
      } else if (cat === Categorie.ALIMENTAIRE) {
        dateExpiration.setValidators([Validators.required]);
      }

      [reference, matricule, dateExpiration].forEach(ctrl => ctrl.updateValueAndValidity());
    });
  }

  onFileChanged(file: File | null): void {
    this.selectedFile = file;
  }

  onSubmit(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    const formData = new FormData();
    const productData = this.productForm.value;
    const productBlob = new Blob([JSON.stringify(productData)], { type: 'application/json' });
    formData.append('produit', productBlob);

    if (this.selectedFile) {
      formData.append('fichier', this.selectedFile, this.selectedFile.name);
    }
    
    if (this.isEditMode && this.productToEdit) {
      this.stateService.updateProduct(this.productToEdit.id, formData);
    } else {
      this.stateService.createProduct(formData);
    }
    
    this.formClosed.emit();
  }
}
