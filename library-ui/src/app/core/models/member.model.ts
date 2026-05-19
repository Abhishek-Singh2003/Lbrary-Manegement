export type MemberStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED' | 'EXPIRED';

export interface Member {
  id: number;
  name: string;
  email: string;
  phone: string;
  status: MemberStatus;
  createdAt: string;
  updatedAt: string;
}

export interface MemberRequest {
  name: string;
  email: string;
  phone: string;
}

export interface MemberSearch {
  name?: string;
  email?: string;
  status?: MemberStatus | null;
}

export const MEMBER_STATUSES: MemberStatus[] = ['ACTIVE', 'INACTIVE', 'SUSPENDED', 'EXPIRED'];
