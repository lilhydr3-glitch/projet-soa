import { Routes } from '@angular/router';

import { AddVoitureComponent } from './add-voiture/add-voiture.component';
import { authGuard } from './auth.guard';
import { ForbiddenComponent } from './forbidden/forbidden.component';
import { ListeAgencesComponent } from './liste-agences/liste-agences.component';
import { LoginComponent } from './login/login.component';
import { RechercheParCategorieComponent } from './recherche-par-categorie/recherche-par-categorie.component';
import { RechercheParNomComponent } from './recherche-par-nom/recherche-par-nom.component';
import { RegisterComponent } from './register/register.component';
import { UpdateVoitureComponent } from './update-voiture/update-voiture.component';
import { voitureGuard } from './voiture.guard';
import { VoituresComponent } from './voitures/voitures.component';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  { path: 'voitures', component: VoituresComponent, canActivate: [authGuard] },
  {
    path: 'add-voiture',
    component: AddVoitureComponent,
    canActivate: [authGuard, voitureGuard],
  },
  {
    path: 'updateVoiture/:id',
    component: UpdateVoitureComponent,
    canActivate: [authGuard, voitureGuard],
  },

  {
    path: 'rechercheParNom',
    component: RechercheParNomComponent,
    canActivate: [authGuard],
  },
  {
    path: 'rechercheParCategorie',
    component: RechercheParCategorieComponent,
    canActivate: [authGuard],
  },
  { path: 'listeAgences', component: ListeAgencesComponent, canActivate: [authGuard] },

  { path: 'app-forbidden', component: ForbiddenComponent },
  { path: '**', redirectTo: 'login' },
];
