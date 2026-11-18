import { Pipe, PipeTransform } from '@angular/core';

import { Voiture } from './model/voiture.model';

/** Filtre les voitures en fonction du texte saisi (marque, modele, immatriculation). */
@Pipe({
  name: 'searchFilter',
  standalone: true,
})
export class SearchFilterPipe implements PipeTransform {
  transform(list: Voiture[], filterText: string): Voiture[] {
    if (!list) return [];
    const texte = (filterText ?? '').toLowerCase();
    return list.filter((item) =>
      `${item.marque} ${item.modele} ${item.immatriculation ?? ''}`.toLowerCase().includes(texte),
    );
  }
}
