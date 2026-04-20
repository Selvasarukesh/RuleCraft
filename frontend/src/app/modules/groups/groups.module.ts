// src/app/modules/groups/groups.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { GroupsListComponent } from './groups-list/groups-list.component';
import { RulesListComponent } from './rules-list/rules-list.component';

const routes: Routes = [
  { path: '', component: GroupsListComponent },
  { path: ':id', component: RulesListComponent }
];

@NgModule({
  declarations: [GroupsListComponent, RulesListComponent],
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterModule.forChild(routes)]
})
export class GroupsModule {}
