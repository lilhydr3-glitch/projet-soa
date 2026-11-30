import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Voiture } from '../model/voiture.model';

@Injectable({
  providedIn: 'root',
})
export class VoitureService {
  // URL relative : le proxy Angular (developpement) ou nginx (conteneur) route /locationvoiture.
  apiURL: string = '/locationvoiture/api';

  constructor(private http: HttpClient) {}

  listeVoiture(): Observable<Voiture[]> {
    return this.http.get<Voiture[]>(this.apiURL + '/voitures');
  }

  consulterVoiture(id: number): Observable<Voiture> {
    return this.http.get<Voiture>(this.apiURL + '/voitures/' + id);
  }

  ajouterVoiture(voiture: Voiture): Observable<Voiture> {
    return this.http.post<Voiture>(this.apiURL + '/voitures', voiture);
  }

  updateVoiture(voiture: Voiture): Observable<Voiture> {
    return this.http.put<Voiture>(this.apiURL + '/voitures/' + voiture.idVoiture, voiture);
  }

  supprimerVoiture(id: number) {
    return this.http.delete(this.apiURL + '/voitures/' + id);
  }

  /** Recherche par categorie : SUV, Sport, Citadine, Berline, Luxe. */
  rechercherParCategorie(categorie: string): Observable<Voiture[]> {
    return this.http.get<Voiture[]>(
      this.apiURL + '/voitures/categorie/' + encodeURIComponent(categorie),
    );
  }
}
