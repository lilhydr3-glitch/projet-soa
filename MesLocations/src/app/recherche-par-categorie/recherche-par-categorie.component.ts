import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { CATEGORIES } from '../model/categories';
import { Voiture } from '../model/voiture.model';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-recherche-par-categorie',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './recherche-par-categorie.component.html',
})
export class RechercheParCategorieComponent {
  categories = CATEGORIES;
  voitures!: Voiture[];
  categorie = '';

  constructor(private voitureService: VoitureService) {}

  onChange() {
    if (this.categorie) {
      this.voitureService
        .rechercherParCategorie(this.categorie)
        .subscribe((voitures) => (this.voitures = voitures));
    } else {
      this.voitures = [];
    }
  }
}
