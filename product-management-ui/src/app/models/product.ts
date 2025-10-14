export enum Categorie {
  INFORMATIQUE = 'INFORMATIQUE',
  VEHICULE = 'VEHICULE',
  ALIMENTAIRE = 'ALIMENTAIRE',
}

export interface Product {
  id: number;
  nom: string;
  prix: number;
  categorie: Categorie;
  reference?: string;
  matricule?: string;
  dateExpiration?: string;
  creationDate?: string;
  fichier?: string;
}