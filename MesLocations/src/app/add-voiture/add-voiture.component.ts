import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { CATEGORIES } from '../model/categories';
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
  categories = CATEGORIES;

  constructor(
    private voitureService: VoitureService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.newVoiture.disponible = true;
  }

  addVoiture() {
    this.voitureService.ajouterVoiture(this.newVoiture).subscribe(() => {
      this.router.navigate(['/voitures']);
    });
  }
}
