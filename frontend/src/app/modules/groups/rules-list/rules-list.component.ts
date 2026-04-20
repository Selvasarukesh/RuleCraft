// src/app/modules/groups/rules-list/rules-list.component.ts
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AbstractControl, FormArray, FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { ApiService } from '../../../core/services/api.service';
import { Rule, RuleGroup, Condition, OPERATORS, FIELD_TYPES } from '../../../shared/models';

@Component({
  selector: 'app-rules-list',
  templateUrl: './rules-list.component.html',
  styleUrls: ['./rules-list.component.scss']
})
export class RulesListComponent implements OnInit {
  group: RuleGroup | null = null;
  rules: Rule[] = [];
  loading = true;
  showRuleDialog = false;
  editingRule: Rule | null = null;
  saving = false;
  ruleForm: FormGroup;
  logicControl = new FormControl('AND');
  operators = OPERATORS;
  fieldTypes = FIELD_TYPES;
  groupId = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private api: ApiService,
    private fb: FormBuilder,
    private toastr: ToastrService
  ) {
    this.ruleForm = this.buildRuleForm();
  }

  ngOnInit(): void {
    this.groupId = this.route.snapshot.paramMap.get('id') || '';
    this.api.getGroup(this.groupId).subscribe(g => this.group = g);
    this.loadRules();
  }

  loadRules(): void {
    this.loading = true;
    this.api.getRules(this.groupId).subscribe({
      next: r => { this.rules = r; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  get activeCount(): number { return this.rules.filter(r => r.enabled).length; }

  // ── Form helpers ──────────────────────────────────────────────────────────
  buildRuleForm(): FormGroup {
    return this.fb.group({
      name: ['', Validators.required],
      description: [''],
      priority: [0],
      fireMode: ['FIRST_MATCH'],
      enabled: [true],
      conditionLogic: ['AND'],
      conditions: this.fb.array([]),
      outputFields: this.fb.array([])
    });
  }

  get conditionsArray(): FormArray { return this.ruleForm.get('conditions') as FormArray; }
  get outputFieldsArray(): FormArray { return this.ruleForm.get('outputFields') as FormArray; }
  get rf() { return this.ruleForm.controls; }

  private createCondition(data?: Partial<Condition>): FormGroup {
    return this.fb.group({
      conditionType: [data?.conditionType || 'LEAF'],
      fieldType: [data?.fieldType || 'STRING'],
      fieldName: [data?.fieldName || ''],
      operator: [data?.operator || 'EQUALS'],
      fieldValue: [data?.fieldValue || ''],
      children: this.fb.array([])
    });
  }

  addCondition(parentArray?: FormArray): void {
    const array = parentArray || this.conditionsArray;
    array.push(this.createCondition());
  }

  addGroup(parentArray?: FormArray): void {
    const array = parentArray || this.conditionsArray;
    const group = this.createCondition({ conditionType: 'OR' });
    this.getChildrenArray(group).push(this.createCondition());
    array.push(group);
  }

  removeCondition(i: number, parentArray?: FormArray): void {
    const array = parentArray || this.conditionsArray;
    array.removeAt(i);
  }

  addOutputField(): void {
    this.outputFieldsArray.push(this.fb.group({
      key: ['', Validators.required],
      value: [''],
      valueType: ['string']
    }));
  }

  removeOutputField(i: number): void { this.outputFieldsArray.removeAt(i); }

  isNullOp(op: string): boolean { return op === 'IS_NULL' || op === 'IS_NOT_NULL'; }

  // ── Dialog ────────────────────────────────────────────────────────────────
  openRuleDialog(): void {
    this.editingRule = null;
    this.ruleForm = this.buildRuleForm();
    this.logicControl.setValue('AND');
    this.showRuleDialog = true;
  }

  editRule(r: Rule): void {
    this.editingRule = r;
    this.ruleForm = this.buildRuleForm();
    this.ruleForm.patchValue({
      name: r.name, description: r.description,
      priority: r.priority, fireMode: r.fireMode, enabled: r.enabled
    });

    // Load root conditions and nested groups
    r.conditions.forEach(c => this.conditionsArray.push(this.buildConditionForm(c)));

    const root = r.conditions.length === 1 ? r.conditions[0] : null;
    if (root && root.conditionType !== 'LEAF') {
      this.ruleForm.patchValue({ conditionLogic: root.conditionType });
    } else {
      this.ruleForm.patchValue({ conditionLogic: 'AND' });
    }

    // Load output fields
    if (r.outputTemplate) {
      Object.entries(r.outputTemplate).forEach(([key, value]) => {
        const isNum = typeof value === 'number';
        const isBool = typeof value === 'boolean';
        this.outputFieldsArray.push(this.fb.group({
          key: [key], value: [String(value)],
          valueType: [isNum ? 'number' : isBool ? 'boolean' : 'string']
        }));
      });
    }

    this.ruleForm.updateValueAndValidity();
    this.showRuleDialog = true;
  }

  closeRuleDialog(): void {
    this.showRuleDialog = false;
    this.editingRule = null;
  }

  saveRule(): void {
    if (this.ruleForm.get('name')?.invalid) {
      this.ruleForm.markAllAsTouched(); return;
    }
    this.saving = true;
    const fv = this.ruleForm.value;

    // Build conditions tree
    let conditions = this.buildConditionRequest(this.conditionsArray);
    if (fv.conditionLogic === 'OR' && conditions.length > 1) {
      conditions = [{ conditionType: 'OR', children: conditions }];
    }

    // Build output template
    const outputTemplate: Record<string, any> = {};
    (fv.outputFields as any[]).forEach(f => {
      if (f.key) {
        let v: any = f.value;
        if (f.valueType === 'number') v = Number(v);
        else if (f.valueType === 'boolean') v = v === 'true';
        outputTemplate[f.key] = v;
      }
    });

    const payload = {
      name: fv.name, description: fv.description,
      priority: fv.priority || 0, fireMode: fv.fireMode,
      enabled: fv.enabled, conditions, outputTemplate
    };

    const req = this.editingRule
      ? this.api.updateRule(this.groupId, this.editingRule.id, payload)
      : this.api.createRule(this.groupId, payload);

    req.subscribe({
      next: () => {
        this.toastr.success(this.editingRule ? 'Rule updated' : 'Rule created');
        this.closeRuleDialog();
        this.loadRules();
        this.saving = false;
      },
      error: (e) => {
        this.toastr.error(e?.error?.message || 'Failed to save rule');
        this.saving = false;
      }
    });
  }

  toggleRule(r: Rule): void {
    this.api.toggleRule(this.groupId, r.id).subscribe({
      next: updated => {
        r.enabled = updated.enabled;
        this.toastr.success(`Rule ${updated.enabled ? 'enabled' : 'disabled'}`);
      },
      error: () => this.toastr.error('Failed to toggle')
    });
  }

  deleteRule(r: Rule): void {
    if (!confirm(`Delete rule "${r.name}"?`)) return;
    this.api.deleteRule(this.groupId, r.id).subscribe({
      next: () => {
        this.rules = this.rules.filter(x => x.id !== r.id);
        this.toastr.success('Rule deleted');
      },
      error: () => this.toastr.error('Failed to delete')
    });
  }

  openEvaluator(): void {
    this.router.navigate(['/evaluator'], { queryParams: { group: this.group?.name } });
  }

  conditionSummary(r: Rule): string {
    const leaves = this.flattenConditions(r.conditions);
    if (leaves.length === 0) return 'Always fires';
    if (leaves.length === 1) {
      const c = leaves[0];
      return `${c.fieldName} ${c.operator} ${c.fieldValue || ''}`.trim();
    }
    return `${leaves.length} conditions`;
  }

  outputKeys(r: Rule): string[] {
    return r.outputTemplate ? Object.keys(r.outputTemplate) : [];
  }

  private flattenConditions(conditions: Condition[]): Condition[] {
    const result: Condition[] = [];
    const traverse = (c: Condition) => {
      if (c.conditionType === 'LEAF') result.push(c);
      c.children?.forEach(traverse);
    };
    conditions.forEach(traverse);
    return result;
  }

  private buildConditionForm(condition: Condition): FormGroup {
    const children = this.fb.array([]);
    condition.children?.forEach(child => children.push(this.buildConditionForm(child)));
    return this.fb.group({
      conditionType: [condition.conditionType || 'LEAF'],
      fieldType: [condition.fieldType || 'STRING'],
      fieldName: [condition.fieldName || ''],
      operator: [condition.operator || 'EQUALS'],
      fieldValue: [condition.fieldValue || ''],
      children
    });
  }

  isLeaf(control: AbstractControl): boolean {
    return control.get('conditionType')?.value === 'LEAF';
  }

  private getChildrenArray(control: AbstractControl): FormArray {
    return control.get('children') as FormArray;
  }

  private buildConditionRequest(array: FormArray): any[] {
    return array.controls.map(control => {
      const conditionType = control.get('conditionType')?.value;
      const req: any = { conditionType };

      if (conditionType === 'LEAF') {
        req.fieldType = control.get('fieldType')?.value;
        req.fieldName = control.get('fieldName')?.value;
        req.operator = control.get('operator')?.value;
        req.fieldValue = control.get('fieldValue')?.value;
      }

      const children = this.getChildrenArray(control);
      if (children.length > 0) {
        req.children = this.buildConditionRequest(children);
      }
      return req;
    });
  }
}
