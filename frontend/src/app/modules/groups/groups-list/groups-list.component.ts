// src/app/modules/groups/groups-list/groups-list.component.ts
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { ApiService } from '../../../core/services/api.service';
import { RuleGroup } from '../../../shared/models';

@Component({
  selector: 'app-groups-list',
  templateUrl: './groups-list.component.html',
  styleUrls: ['./groups-list.component.scss']
})
export class GroupsListComponent implements OnInit {
  groups: RuleGroup[] = [];
  loading = true;
  showDialog = false;
  editing: RuleGroup | null = null;
  saving = false;
  search = '';
  groupForm: FormGroup;

  constructor(
    private api: ApiService,
    private fb: FormBuilder,
    private router: Router,
    private toastr: ToastrService
  ) {
    this.groupForm = this.fb.group({
      name: ['', Validators.required],
      projectName: [''],
      description: [''],
      enabled: [true]
    });
  }

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.api.getGroups().subscribe({
      next: g => { this.groups = g; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  get filtered(): RuleGroup[] {
    if (!this.search.trim()) return this.groups;
    const s = this.search.toLowerCase();
    return this.groups.filter(g =>
      g.name.toLowerCase().includes(s) ||
      g.projectName?.toLowerCase().includes(s) ||
      g.description?.toLowerCase().includes(s)
    );
  }

  openGroup(g: RuleGroup): void {
    this.router.navigate(['/groups', g.id]);
  }

  openDialog(): void {
    this.editing = null;
    this.groupForm.reset({ enabled: true });
    this.showDialog = true;
  }

  editGroup(g: RuleGroup): void {
    this.editing = g;
    this.groupForm.patchValue(g);
    this.showDialog = true;
  }

  closeDialog(): void {
    this.showDialog = false;
    this.editing = null;
    this.groupForm.reset({ enabled: true });
  }

  saveGroup(): void {
    if (this.groupForm.invalid) { this.groupForm.markAllAsTouched(); return; }
    this.saving = true;
    const val = this.groupForm.value;
    const req = this.editing
      ? this.api.updateGroup(this.editing.id, val)
      : this.api.createGroup(val);

    req.subscribe({
      next: () => {
        this.toastr.success(this.editing ? 'Group updated' : 'Group created');
        this.closeDialog();
        this.load();
        this.saving = false;
      },
      error: (e) => {
        this.toastr.error(e?.error?.message || 'Failed to save');
        this.saving = false;
      }
    });
  }

  toggleGroup(g: RuleGroup): void {
    this.api.toggleGroup(g.id).subscribe({
      next: updated => {
        g.enabled = updated.enabled;
        this.toastr.success(`Group ${updated.enabled ? 'enabled' : 'disabled'}`);
      },
      error: () => this.toastr.error('Failed to toggle')
    });
  }

  deleteGroup(g: RuleGroup): void {
    if (!confirm(`Delete group "${g.name}"? This will delete all rules inside it.`)) return;
    this.api.deleteGroup(g.id).subscribe({
      next: () => {
        this.groups = this.groups.filter(x => x.id !== g.id);
        this.toastr.success('Group deleted');
      },
      error: () => this.toastr.error('Failed to delete')
    });
  }

  copyGroupId(groupId: string): void {
    navigator.clipboard.writeText(groupId).then(
      () => this.toastr.success('Group ID copied'),
      () => this.toastr.error('Unable to copy Group ID')
    );
  }

  get gf() { return this.groupForm.controls; }
}
