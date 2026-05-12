import {Component, effect, OnInit, signal} from '@angular/core';
import { CommonModule } from '@angular/common';
import { DocumentService } from './services/document.service';
import { DocumentSummary } from './models/document-summary.model';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class App implements OnInit {
  title = 'frontend_ai';
  selectedFile: File | null = null;
  loading = false;

  summaries = signal<DocumentSummary[]>([]);
  latestSummary: DocumentSummary | null = null;
  error: string | null = null;

  constructor(private documentService: DocumentService) {

  }



  ngOnInit(): void {
    this.loadHistory();
  }

  loadHistory(): void {
    this.documentService.getAllSummaries().subscribe({
      next: (data) => {
        console.log(data)
        this.summaries.set(data);      },
      error: (err) => {
        console.error('Error loading history:', err);
      }
    });
  }

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    if (file) {
      if (file.type !== 'application/pdf') {
        this.error = 'Veuillez sélectionner un fichier PDF.';
        return;
      }
      this.selectedFile = file;
      this.error = null;
    }
  }

  onUpload(): void {
    if (!this.selectedFile) return;

    this.loading = true;
    this.error = null;

    this.documentService.uploadAndSummarize(this.selectedFile).subscribe({
      next: (result) => {
        this.latestSummary = result;
        this.loading = false;
        this.selectedFile = null;
        this.loadHistory();
      },
      error: (err) => {
        this.error = 'Erreur lors du résumé. Veuillez réessayer plus tard.';
        this.loading = false;
        console.error(err);
      }
    });
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
  }

  onDrop(event: DragEvent) {
    event.preventDefault();
    if (event.dataTransfer?.files && event.dataTransfer.files.length > 0) {
      const file = event.dataTransfer.files[0];
      if (file.type === 'application/pdf') {
        this.selectedFile = file;
        this.error = null;
      } else {
        this.error = 'Veuillez sélectionner un fichier PDF.';
      }
    }
  }
}
