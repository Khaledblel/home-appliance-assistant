import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService, Appliance, errorMessage, label, Manual, Note, today } from './api.service';

@Component({
  selector: 'app-appliance-list',
  imports: [FormsModule],
  templateUrl: './appliance-list.html'
})
export class ApplianceList {
  private api = inject(ApiService);

  edit = output<Appliance>();

  label = label;
  appliances = signal<Appliance[]>([]);
  manuals = signal<Manual[]>([]);
  error = signal('');

  openId = signal(0);
  notes = signal<Note[]>([]);
  noteDate = signal(today());
  noteText = signal('');
  sending = signal(false);

  constructor() {
    this.load();
  }

  load() {
    return this.run(async () => {
      this.appliances.set(await this.api.getAppliances());
      this.manuals.set(await this.api.getManuals());
    });
  }

  manualsOf(appliance: Appliance) {
    return this.manuals().filter(manual => manual.applianceId === appliance.id);
  }

  async remove(appliance: Appliance) {
    if (!confirm(`Delete ${label(appliance)}, its notes and its manuals?`)) {
      return;
    }
    await this.run(async () => {
      await this.api.deleteManuals(appliance.id);
      await this.api.deleteAppliance(appliance.id);
      this.openId.set(0);
      await this.load();
    });
  }

  async toggle(appliance: Appliance) {
    if (this.openId() === appliance.id) {
      this.openId.set(0);
      return;
    }
    await this.run(async () => {
      this.notes.set(await this.api.getNotes(appliance.id));
      this.openId.set(appliance.id);
    });
  }

  async addNote(appliance: Appliance) {
    await this.run(async () => {
      await this.api.addNote(appliance.id, this.noteDate(), this.noteText());
      this.noteText.set('');
      this.notes.set(await this.api.getNotes(appliance.id));
    });
  }

  async removeNote(appliance: Appliance, note: Note) {
    await this.run(async () => {
      await this.api.deleteNote(note.id);
      this.notes.set(await this.api.getNotes(appliance.id));
    });
  }

  async addManual(appliance: Appliance, pdf: HTMLInputElement) {
    this.sending.set(true);
    await this.run(async () => {
      await this.api.addManual(appliance.id, label(appliance), pdf.files![0]);
      pdf.value = '';
      this.manuals.set(await this.api.getManuals());
    });
    this.sending.set(false);
  }

  async removeManual(manual: Manual) {
    await this.run(async () => {
      await this.api.deleteManual(manual.applianceId, manual.file);
      this.manuals.set(await this.api.getManuals());
    });
  }

  private async run(action: () => Promise<void>) {
    this.error.set('');
    try {
      await action();
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }
}
