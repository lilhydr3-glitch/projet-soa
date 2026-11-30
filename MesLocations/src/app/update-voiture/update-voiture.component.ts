import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { CATEGORIES } from '../model/categories';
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
  categories = CATEGORIES;

  constructor(
    private activatedRoute: ActivatedRoute,
    private router: Router,
    private voitureService: VoitureService,
  ) {}

  ngOnInit(): void {
    this.voitureService
      .consulterVoiture(this.activatedRoute.snapshot.params['id'])
      .subscribe((voiture) => {
        this.currentVoiture = voiture;
      });
  }

  updateVoiture() {
    this.voitureService.updateVoiture(this.currentVoiture).subscribe(() => {
      this.router.navigate(['voitures']);
    });
  }
}
