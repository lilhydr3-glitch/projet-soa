import { Agence } from './agence.model';

export class Voiture {
  idVoiture!: number;
  marque!: string;
  modele!: string;
  immatriculation!: string;
  prixJour!: number;
  couleur!: string;
  annee!: number;
  disponible!: boolean;
  dateMiseEnService!: Date;
  categorie!: string;
  agence!: Agence;
}
