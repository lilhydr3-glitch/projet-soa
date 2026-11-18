import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { Agence } from '../model/agence.model';
import { Voiture } from '../model/voiture.model';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-update-voiture',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './update-voiture.component.html',
})
export class UpdateVoitureComponent implements OnInit {
  currentVoiture = new Voiture();

  agences!: Agence[];
  updatedAgenceId!: number;

  constructor(
    private activatedRoute: ActivatedRoute,
    private router: Router,
    private voitureService: VoitureService,
  ) {}

  ngOnInit(): void {
    this.voitureService.listeAgences().subscribe((agences) => {
      this.agences = agences;
    });

    this.voitureService
      .consulterVoiture(this.activatedRoute.snapshot.params['id'])
      .subscribe((voiture) => {
        this.currentVoiture = voiture;
        this.updatedAgenceId = this.currentVoiture.agence?.idAgence;
      });
  }

  updateVoiture() {
    this.currentVoiture.agence = this.agences.find(
      (agence) => agence.idAgence == this.updatedAgenceId,
    )!;
    this.voitureService.updateVoiture(this.currentVoiture).subscribe(() => {
      this.router.navigate(['voitures']);
    });
  }
}
