import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Agence } from '../model/agence.model';
import { Voiture } from '../model/voiture.model';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-recherche-par-categorie',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './recherche-par-categorie.component.html',
})
export class RechercheParCategorieComponent implements OnInit {
  agences!: Agence[];
  voitures!: Voiture[];
  idAgence!: number;

  constructor(private voitureService: VoitureService) {}

  ngOnInit(): void {
    this.voitureService.listeAgences().subscribe((agences) => {
      this.agences = agences;
    });
  }

  onChange() {
    if (this.idAgence) {
      this.voitureService
        .rechercherParCategorie(this.idAgence)
        .subscribe((voitures) => (this.voitures = voitures));
    } else {
      this.voitures = [];
    }
  }
}
