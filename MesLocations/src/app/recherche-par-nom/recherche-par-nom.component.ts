import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Voiture } from '../model/voiture.model';
import { SearchFilterPipe } from '../search-filter.pipe';
import { VoitureService } from '../services/voiture.service';

@Component({
  selector: 'app-recherche-par-nom',
  standalone: true,
  imports: [FormsModule, CommonModule, SearchFilterPipe],
  templateUrl: './recherche-par-nom.component.html',
})
export class RechercheParNomComponent implements OnInit {
  voitures!: Voiture[];
  searchTerm!: string;

  constructor(private voitureService: VoitureService) {}

  ngOnInit(): void {
    this.voitureService.listeVoiture().subscribe((voitures) => {
      this.voitures = voitures;
    });
  }
}
