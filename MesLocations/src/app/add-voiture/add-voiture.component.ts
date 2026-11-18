import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Agence } from '../model/agence.model';
import { Voiture } from '../model/voiture.model';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-add-voiture',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-voiture.component.html',
})
export class AddVoitureComponent implements OnInit {
  newVoiture = new Voiture();
  agences!: Agence[];
  newIdAgence!: number;

  constructor(
    private voitureService: VoitureService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.newVoiture.disponible = true;

    this.voitureService.listeAgences().subscribe((agences) => {
      this.agences = agences;
      this.newIdAgence = agences[0]?.idAgence;
    });
  }

  addVoiture() {
    this.newVoiture.agence = this.agences.find((agence) => agence.idAgence == this.newIdAgence)!;
    this.voitureService.ajouterVoiture(this.newVoiture).subscribe(() => {
      this.router.navigate(['/voitures']);
    });
  }
}
