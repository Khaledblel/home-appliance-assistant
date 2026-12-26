import { formatDate } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface ApplianceFields {
  type: string;
  brand: string;
  model: string;
  purchaseDate: string;
  warrantyMonths: number;
}

export interface Appliance extends ApplianceFields {
  id: number;
  warrantyEnd: string;
  underWarranty: boolean;
}

export interface Note {
  id: number;
  noteDate: string;
  text: string;
}

export interface Manual {
  applianceId: number;
  file: string;
}

export interface Source {
  applianceId: number;
  appliance: string;
  file: string;
  page: number;
}

export interface Answer {
  text: string;
  sources: Source[];
}

export function label(appliance: Appliance) {
  return `${appliance.type} ${appliance.brand} ${appliance.model}`;
}

export function today() {
  return formatDate(new Date(), 'yyyy-MM-dd', 'en');
}

export function errorMessage(error: any): string {
  const service = error.url?.includes('/manuals') ? 'mcp-knowledge-server' : 'mcp-tools-server';
  return error.error?.detail ?? `${service} failed or isn't responding.`;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getAppliances() {
    return firstValueFrom(this.http.get<Appliance[]>('/api/appliances'));
  }

  addAppliance(fields: ApplianceFields) {
    return firstValueFrom(this.http.post<Appliance>('/api/appliances', fields));
  }

  updateAppliance(id: number, fields: ApplianceFields) {
    return firstValueFrom(this.http.put<Appliance>(`/api/appliances/${id}`, fields));
  }

  deleteAppliance(id: number) {
    return firstValueFrom(this.http.delete<void>(`/api/appliances/${id}`));
  }

  getNotes(applianceId: number) {
    return firstValueFrom(this.http.get<Note[]>(`/api/appliances/${applianceId}/notes`));
  }

  addNote(applianceId: number, noteDate: string, text: string) {
    return firstValueFrom(this.http.post<Note>(`/api/appliances/${applianceId}/notes`, { noteDate, text }));
  }

  deleteNote(id: number) {
    return firstValueFrom(this.http.delete<void>(`/api/notes/${id}`));
  }

  getManuals() {
    return firstValueFrom(this.http.get<Manual[]>('/manuals'));
  }

  addManual(applianceId: number, appliance: string, file: File) {
    const body = new FormData();
    body.append('appliance', appliance);
    body.append('file', file);
    return firstValueFrom(this.http.post<void>(`/manuals/${applianceId}`, body));
  }

  deleteManual(applianceId: number, file: string) {
    return firstValueFrom(this.http.delete<void>(`/manuals/${applianceId}/${file}`));
  }

  deleteManuals(applianceId: number) {
    return firstValueFrom(this.http.delete<void>(`/manuals/${applianceId}`));
  }

  ask(conversationId: string, message: string) {
    return firstValueFrom(this.http.post<Answer>('/ask', { conversationId, message }));
  }
}
