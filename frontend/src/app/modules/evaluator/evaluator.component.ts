// src/app/modules/evaluator/evaluator.component.ts
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { ApiService } from '../../core/services/api.service';
import { EvaluationResponse, RuleGroup } from '../../shared/models';

@Component({
  selector: 'app-evaluator',
  templateUrl: './evaluator.component.html',
  styleUrls: ['./evaluator.component.scss']
})
export class EvaluatorComponent implements OnInit {
  groups: RuleGroup[] = [];
  selectedGroupId = '';  // Primary selection using UUID
  selectedGroupName = '';  // Display reference
  facts: Array<{ key: string; value: string }> = [{ key: '', value: '' }];
  result: EvaluationResponse | null = null;
  loading = false;

  constructor(
    private api: ApiService,
    private route: ActivatedRoute,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.api.getGroups().subscribe(g => {
      this.groups = g;
      // Check for group ID in query params (preferred)
      const qGroupId = this.route.snapshot.queryParamMap.get('groupId');
      if (qGroupId) {
        this.selectGroup(qGroupId);
      } else {
        // Fallback: check for group name in query params (legacy)
        const qGroup = this.route.snapshot.queryParamMap.get('group');
        if (qGroup) {
          const foundGroup = this.groups.find(grp => grp.name === qGroup);
          if (foundGroup) {
            this.selectGroup(foundGroup.id);
          }
        }
      }
    });
  }

  /**
   * Select a group by its UUID
   */
  selectGroup(groupId: string): void {
    const group = this.groups.find(g => g.id === groupId);
    if (group) {
      this.selectedGroupId = groupId;
      this.selectedGroupName = group.name;
    }
  }

  addFact(): void { this.facts.push({ key: '', value: '' }); }
  removeFact(i: number): void { this.facts.splice(i, 1); }
  clearAll(): void { this.facts = [{ key: '', value: '' }]; this.result = null; }

  evaluate(dryRun: boolean): void {
    if (!this.selectedGroupId) { 
      this.toastr.warning('Select a group first'); 
      return; 
    }
    
    const factsObj: Record<string, any> = {};
    this.facts.forEach(f => {
      if (f.key.trim()) {
        const v = f.value.trim();
        // Auto-detect numbers and booleans
        if (v === 'true') factsObj[f.key.trim()] = true;
        else if (v === 'false') factsObj[f.key.trim()] = false;
        else if (!isNaN(Number(v)) && v !== '') factsObj[f.key.trim()] = Number(v);
        else factsObj[f.key.trim()] = v;
      }
    });

    this.loading = true;
    const req = dryRun
      ? this.api.dryRun({ 
          groupId: this.selectedGroupId, 
          groupName: this.selectedGroupName,
          facts: factsObj, 
          dryRun: true 
        })
      : this.api.evaluate({ 
          groupId: this.selectedGroupId, 
          groupName: this.selectedGroupName,
          facts: factsObj 
        });

    req.subscribe({
      next: r => { this.result = r; this.loading = false; },
      error: e => {
        this.toastr.error(e?.error?.message || 'Evaluation failed');
        this.loading = false;
      }
    });
  }

  get resultEntries(): Array<{ key: string; value: any }> {
    if (!this.result?.result) return [];
    return Object.entries(this.result.result).map(([key, value]) => ({ key, value }));
  }

  formatValue(v: any): string {
    if (typeof v === 'string') return `"${v}"`;
    return String(v);
  }

  valueClass(v: any): string {
    if (typeof v === 'string') return 'val-string';
    if (typeof v === 'number') return 'val-number';
    if (typeof v === 'boolean') return 'val-bool';
    return 'val-null';
  }

  /**
   * Copy the selected group ID to clipboard and show feedback
   */
  copyToClipboard(): void {
    if (!this.selectedGroupId) return;
    navigator.clipboard.writeText(this.selectedGroupId).then(
      () => {
        this.toastr.success('Group ID copied to clipboard');
      },
      () => {
        this.toastr.error('Failed to copy Group ID');
      }
    );
  }
  //   this.facts = samples[type] || this.facts;
  // }

  trackByIndex(index: number, item: { key: string; value: string }): number {
    return index;
  }
}
