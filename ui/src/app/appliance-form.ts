import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService, Appliance, ApplianceFields, errorMessage, label, today } from './api.service';

const EMPTY: ApplianceFields = { type: '', brand: '', model: '', purchaseDate: '', warrantyMonths: 24 };

@Component({
  selector: 'app-appliance-form',
  imports: [FormsModule],
  templateUrl: './appliance-form.html'
})
export class ApplianceForm {
  private api = inject(ApiService);

  saved = output();

  editedId = signal(0);
  fields = signal({ ...EMPTY });
  note = signal('');
  step = signal('');
  errors = signal<string[]>([]);

  edit(appliance: Appliance) {
    const { type, brand, model, purchaseDate, warrantyMonths } = appliance;
    this.editedId.set(appliance.id);
    this.fields.set({ type, brand, model, purchaseDate, warrantyMonths });
  }

  cancel() {
    this.editedId.set(0);
    this.fields.set({ ...EMPTY });
  }

  async save(pdfs: HTMLInputElement) {
    this.errors.set([]);
    this.step.set('Saving…');
    try {
      if (this.editedId()) {
        await this.api.updateAppliance(this.editedId(), this.fields());
        this.cancel();
      } else {
        await this.add(pdfs);
      }
    } catch (error) {
      this.showError(error);
    }
    this.step.set('');
    this.saved.emit();
  }

  private async add(pdfs: HTMLInputElement) {
    const note = this.note();
    const files = Array.from(pdfs.files!);
    const appliance = await this.api.addAppliance(this.fields());
    this.fields.set({ ...EMPTY });
    this.note.set('');
    pdfs.value = '';
    if (note) {
      await this.api.addNote(appliance.id, today(), note);
    }
    for (const file of files) {
      this.step.set(`Indexing ${file.name}…`);
      await this.sendManual(appliance, file);
    }
  }

  private async sendManual(appliance: Appliance, file: File) {
    try {
      await this.api.addManual(appliance.id, label(appliance), file);
    } catch (error) {
      this.showError(error);
    }
  }

  private showError(error: unknown) {
    this.errors.update(errors => [...errors, errorMessage(error)]);
  }
}
