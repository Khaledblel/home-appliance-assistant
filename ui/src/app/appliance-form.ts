import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService, ApplianceFields, errorMessage, label, today } from './api.service';

const EMPTY: ApplianceFields = { type: '', brand: '', model: '', purchaseDate: '', warrantyMonths: 24 };

@Component({
  selector: 'app-appliance-form',
  imports: [FormsModule],
  templateUrl: './appliance-form.html'
})
export class ApplianceForm {
  private api = inject(ApiService);

  saved = output();

  fields = signal({ ...EMPTY });
  note = signal('');
  step = signal('');
  errors = signal<string[]>([]);

  async save(pdfs: HTMLInputElement) {
    const note = this.note();
    const files = Array.from(pdfs.files!);
    this.errors.set([]);
    this.step.set('Saving…');
    try {
      const appliance = await this.api.addAppliance(this.fields());
      this.fields.set({ ...EMPTY });
      this.note.set('');
      pdfs.value = '';
      if (note) {
        await this.api.addNote(appliance.id, today(), note);
      }
      for (const file of files) {
        this.step.set(`Sending ${file.name}…`);
        await this.sendManual(appliance.id, label(appliance), file);
      }
    } catch (error) {
      this.showError(error);
    }
    this.step.set('');
    this.saved.emit();
  }

  private async sendManual(applianceId: number, appliance: string, file: File) {
    try {
      await this.api.addManual(applianceId, appliance, file);
    } catch (error) {
      this.showError(error);
    }
  }

  private showError(error: unknown) {
    this.errors.update(errors => [...errors, errorMessage(error)]);
  }
}
