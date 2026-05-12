import {inject, Injectable} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DocumentSummary } from '../models/document-summary.model';

@Injectable({
  providedIn: 'root'
})
export class DocumentService {

  private apiUrl = 'http://localhost:8082/api/documents';

  private http = inject(HttpClient);

  uploadAndSummarize(file: File): Observable<DocumentSummary> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<DocumentSummary>(`${this.apiUrl}/upload`, formData);
  }

  getAllSummaries(): Observable<DocumentSummary[]> {
    return this.http.get<DocumentSummary[]>(this.apiUrl);
  }
}
