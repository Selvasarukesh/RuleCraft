// src/app/modules/layout/layout.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { LayoutComponent } from './layout.component';

const routes: Routes = [{
  path: '',
  component: LayoutComponent,
  children: [
    { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
    { path: 'dashboard', loadChildren: () => import('../dashboard/dashboard.module').then(m => m.DashboardModule) },
    { path: 'groups', loadChildren: () => import('../groups/groups.module').then(m => m.GroupsModule) },
    { path: 'evaluator', loadChildren: () => import('../evaluator/evaluator.module').then(m => m.EvaluatorModule) }
  ]
}];

@NgModule({
  declarations: [LayoutComponent],
  imports: [CommonModule, RouterModule.forChild(routes)]
})
export class LayoutModule {}
