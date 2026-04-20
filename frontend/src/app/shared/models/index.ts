// src/app/shared/models/index.ts

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp: string;
}

export interface RuleGroup {
  id: string;
  name: string;
  description?: string;
  projectName?: string;
  enabled: boolean;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
  ruleCount: number;
  activeRuleCount: number;
}

export interface Rule {
  id: string;
  groupId: string;
  groupName: string;
  name: string;
  description?: string;
  priority: number;
  enabled: boolean;
  fireMode: string;
  outputTemplate?: Record<string, any>;
  conditions: Condition[];
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface Condition {
  id?: string;
  conditionType: 'LEAF' | 'AND' | 'OR' | 'NOT';
  parentId?: string;
  fieldName?: string;
  operator?: string;
  fieldValue?: string;
  fieldType?: string;
  displayOrder?: number;
  children?: Condition[];
}

export interface EvaluationRequest {
  groupId: string;  // UUID of the group (required for proper multi-user isolation)
  groupName?: string;  // Group name (optional, for reference only)
  facts: Record<string, any>;
  dryRun?: boolean;
}

export interface EvaluationResponse {
  matched: boolean;
  matchedRuleId?: string;
  matchedRuleName?: string;
  result: Record<string, any>;
  inputFacts: Record<string, any>;
  evaluationTimeMs: number;
  trace: TraceEntry[];
  evaluatedAt: string;
}

export interface TraceEntry {
  ruleId: string;
  ruleName: string;
  priority: number;
  matched: boolean;
  reason: string;
}

export interface DashboardStats {
  totalGroups: number;
  totalRules: number;
  activeRules: number;
  totalEvaluations: number;
  matchedEvaluations: number;
  matchRate: number;
  recentActivity: RecentActivity[];
}

export interface RecentActivity {
  action: string;
  entity: string;
  changedBy: string;
  changedAt: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  fullName?: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  fullName: string;
  role: string;
  expiresIn: number;
}

export const OPERATORS = [
  { value: 'EQUALS', label: 'Equals', types: ['STRING','NUMBER','BOOLEAN'] },
  { value: 'NOT_EQUALS', label: 'Not Equals', types: ['STRING','NUMBER','BOOLEAN'] },
  { value: 'GREATER_THAN', label: 'Greater Than', types: ['NUMBER','DATE'] },
  { value: 'GREATER_THAN_OR_EQUAL', label: 'Greater Than or Equal', types: ['NUMBER','DATE'] },
  { value: 'LESS_THAN', label: 'Less Than', types: ['NUMBER','DATE'] },
  { value: 'LESS_THAN_OR_EQUAL', label: 'Less Than or Equal', types: ['NUMBER','DATE'] },
  { value: 'CONTAINS', label: 'Contains', types: ['STRING'] },
  { value: 'NOT_CONTAINS', label: 'Does Not Contain', types: ['STRING'] },
  { value: 'STARTS_WITH', label: 'Starts With', types: ['STRING'] },
  { value: 'ENDS_WITH', label: 'Ends With', types: ['STRING'] },
  { value: 'IN', label: 'In List (comma-separated)', types: ['STRING','NUMBER'] },
  { value: 'NOT_IN', label: 'Not In List', types: ['STRING','NUMBER'] },
  { value: 'IS_NULL', label: 'Is Empty', types: ['STRING','NUMBER','BOOLEAN'] },
  { value: 'IS_NOT_NULL', label: 'Is Not Empty', types: ['STRING','NUMBER','BOOLEAN'] },
];

export const FIELD_TYPES = ['STRING', 'NUMBER', 'BOOLEAN', 'DATE'];
