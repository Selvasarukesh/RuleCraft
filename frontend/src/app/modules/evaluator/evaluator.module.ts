// src/app/modules/evaluator/evaluator.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule, Routes } from '@angular/router';
import { EvaluatorComponent } from './evaluator.component';

const routes: Routes = [{ path: '', component: EvaluatorComponent }];

@NgModule({
  declarations: [EvaluatorComponent],
  imports: [CommonModule, FormsModule, RouterModule.forChild(routes)]
})
export class EvaluatorModule {}
