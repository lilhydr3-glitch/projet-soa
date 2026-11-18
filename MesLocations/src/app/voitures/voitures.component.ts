import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Voiture } from '../model/voiture.model';
import { AuthService } from '../services/auth.service';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-voitures',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './voitures.component.html',
})
export class VoituresComponent implements OnInit {
  voitures!: Voiture[];

  constructor(
    private voitureService: VoitureService,
    public authService: AuthService,
  ) {}

  ngOnInit() {
    this.chargerVoitures();
  }

  chargerVoitures() {
    this.voitureService.listeVoiture().subscribe((voitures) => {
      this.voitures = voitures;
    });
  }

  supprimerVoiture(voiture: Voiture) {
    const conf = confirm(`Etes-vous sûr de supprimer "${voiture.marque} ${voiture.modele}" ?`);
    if (conf) {
      this.voitureService.supprimerVoiture(voiture.idVoiture).subscribe(() => {
        this.chargerVoitures();
      });
    }
  }
}
