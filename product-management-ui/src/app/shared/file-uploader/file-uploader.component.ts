import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-file-uploader',
  templateUrl: './file-uploader.component.html',
  styleUrls: ['./file-uploader.component.css']
})
export class FileUploaderComponent{
  @Output() fileChanged = new EventEmitter<File | null>();

  fileName: string | null = null;
  previewUrl: string | ArrayBuffer | null = null;

  private readonly imageBaseUrl = '/uploads/';

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;

    if (file) {
      this.fileName = file.name;
      this.fileChanged.emit(file);
      if (file.type.startsWith('image/')) {
        const reader = new FileReader();
        reader.onload = () => (this.previewUrl = reader.result);
        reader.readAsDataURL(file);
      } else {
        this.previewUrl = null;
      }
    }
  }

  reset(fileInput?: HTMLInputElement): void {
    if (fileInput) {
      fileInput.value = '';
    }
    this.fileName = null;
    this.previewUrl = null;
    this.fileChanged.emit(null);
  }

}
