import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Agence } from '../model/agence.model';
import { Voiture } from '../model/voiture.model';

@Injectable({
  providedIn: 'root',
})
export class VoitureService {
  apiURL: string = 'http://localhost:8082/locationvoiture/api';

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

  /** Recherche par categorie (agence). */
  rechercherParCategorie(idAgence: number): Observable<Voiture[]> {
    return this.http.get<Voiture[]>(this.apiURL + '/voitures/agence/' + idAgence);
  }

  listeAgences(): Observable<Agence[]> {
    return this.http.get<Agence[]>(this.apiURL + '/agences');
  }

  ajouterAgence(agence: Agence): Observable<Agence> {
    return this.http.post<Agence>(this.apiURL + '/agences', agence);
  }

  updateAgence(agence: Agence): Observable<Agence> {
    return this.http.put<Agence>(this.apiURL + '/agences/' + agence.idAgence, agence);
  }

  supprimerAgence(id: number) {
    return this.http.delete(this.apiURL + '/agences/' + id);
  }
}
