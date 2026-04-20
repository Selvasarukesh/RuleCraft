// src/app/core/services/api.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import {
  ApiResponse, RuleGroup, Rule, EvaluationRequest,
  EvaluationResponse, DashboardStats, LoginRequest, LoginResponse, RegisterRequest
} from '../../shared/models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // ── Auth ─────────────────────────────────────────────────────────────────
  login(req: LoginRequest): Observable<ApiResponse<LoginResponse>> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.base}/auth/login`, req);
  }

  register(req: RegisterRequest): Observable<ApiResponse<LoginResponse>> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.base}/auth/register`, req);
  }

  // ── Dashboard ─────────────────────────────────────────────────────────────
  getDashboardStats(): Observable<DashboardStats> {
    return this.http.get<ApiResponse<DashboardStats>>(`${this.base}/dashboard/stats`)
      .pipe(map(r => r.data));
  }

  // ── Groups ────────────────────────────────────────────────────────────────
  getGroups(): Observable<RuleGroup[]> {
    return this.http.get<ApiResponse<RuleGroup[]>>(`${this.base}/groups`)
      .pipe(map(r => r.data));
  }

  getGroup(id: string): Observable<RuleGroup> {
    return this.http.get<ApiResponse<RuleGroup>>(`${this.base}/groups/${id}`)
      .pipe(map(r => r.data));
  }

  createGroup(body: Partial<RuleGroup>): Observable<RuleGroup> {
    return this.http.post<ApiResponse<RuleGroup>>(`${this.base}/groups`, body)
      .pipe(map(r => r.data));
  }

  updateGroup(id: string, body: Partial<RuleGroup>): Observable<RuleGroup> {
    return this.http.put<ApiResponse<RuleGroup>>(`${this.base}/groups/${id}`, body)
      .pipe(map(r => r.data));
  }

  deleteGroup(id: string): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.base}/groups/${id}`)
      .pipe(map(() => undefined));
  }

  toggleGroup(id: string): Observable<RuleGroup> {
    return this.http.patch<ApiResponse<RuleGroup>>(`${this.base}/groups/${id}/toggle`, {})
      .pipe(map(r => r.data));
  }

  // ── Rules ─────────────────────────────────────────────────────────────────
  getRules(groupId: string): Observable<Rule[]> {
    return this.http.get<ApiResponse<Rule[]>>(`${this.base}/groups/${groupId}/rules`)
      .pipe(map(r => r.data));
  }

  getRule(groupId: string, ruleId: string): Observable<Rule> {
    return this.http.get<ApiResponse<Rule>>(`${this.base}/groups/${groupId}/rules/${ruleId}`)
      .pipe(map(r => r.data));
  }

  createRule(groupId: string, body: Partial<Rule>): Observable<Rule> {
    return this.http.post<ApiResponse<Rule>>(`${this.base}/groups/${groupId}/rules`, body)
      .pipe(map(r => r.data));
  }

  updateRule(groupId: string, ruleId: string, body: Partial<Rule>): Observable<Rule> {
    return this.http.put<ApiResponse<Rule>>(`${this.base}/groups/${groupId}/rules/${ruleId}`, body)
      .pipe(map(r => r.data));
  }

  deleteRule(groupId: string, ruleId: string): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.base}/groups/${groupId}/rules/${ruleId}`)
      .pipe(map(() => undefined));
  }

  toggleRule(groupId: string, ruleId: string): Observable<Rule> {
    return this.http.patch<ApiResponse<Rule>>(
      `${this.base}/groups/${groupId}/rules/${ruleId}/toggle`, {})
      .pipe(map(r => r.data));
  }

  // ── Evaluation ────────────────────────────────────────────────────────────
  evaluate(req: EvaluationRequest): Observable<EvaluationResponse> {
    return this.http.post<ApiResponse<EvaluationResponse>>(`${this.base}/evaluate`, req)
      .pipe(map(r => r.data));
  }

  dryRun(req: EvaluationRequest): Observable<EvaluationResponse> {
    return this.http.post<ApiResponse<EvaluationResponse>>(`${this.base}/evaluate/dry-run`, req)
      .pipe(map(r => r.data));
  }

  getEvalLogs(groupName?: string, page = 0, size = 20): Observable<any> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (groupName) params = params.set('groupName', groupName);
    return this.http.get<ApiResponse<any>>(`${this.base}/evaluate/logs`, { params })
      .pipe(map(r => r.data));
  }
}
