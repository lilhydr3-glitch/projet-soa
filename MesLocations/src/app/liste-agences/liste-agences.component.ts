import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Agence } from '../model/agence.model';
import { AuthService } from '../services/auth.service';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-liste-agences',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './liste-agences.component.html',
})
export class ListeAgencesComponent implements OnInit {
  agences!: Agence[];
  newAgence = new Agence();
  updatedAgence = new Agence();
  modeEdition = false;

  constructor(
    private voitureService: VoitureService,
    public authService: AuthService,
  ) {}

  ngOnInit(): void {
    this.chargerAgences();
  }

  chargerAgences() {
    this.voitureService.listeAgences().subscribe((agences) => {
      this.agences = agences;
    });
  }

  ajouterAgence() {
    this.voitureService.ajouterAgence(this.newAgence).subscribe(() => {
      this.newAgence = new Agence();
      this.chargerAgences();
    });
  }

  editerAgence(agence: Agence) {
    this.updatedAgence = { ...agence };
    this.modeEdition = true;
  }

  updateAgence() {
    this.voitureService.updateAgence(this.updatedAgence).subscribe(() => {
      this.modeEdition = false;
      this.updatedAgence = new Agence();
      this.chargerAgences();
    });
  }

  annuler() {
    this.modeEdition = false;
    this.updatedAgence = new Agence();
  }

  supprimerAgence(agence: Agence) {
    const conf = confirm(`Etes-vous sûr de supprimer l'agence "${agence.nomAgence}" ?`);
    if (conf) {
      this.voitureService.supprimerAgence(agence.idAgence).subscribe(() => {
        this.chargerAgences();
      });
    }
  }
}
