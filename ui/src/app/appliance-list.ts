import { Component, inject, signal } from '@angular/core';

import { ApiService, Appliance, errorMessage, label, Manual } from './api.service';

@Component({
  selector: 'app-appliance-list',
  templateUrl: './appliance-list.html'
})
export class ApplianceList {
  private api = inject(ApiService);

  label = label;
  appliances = signal<Appliance[]>([]);
  manuals = signal<Manual[]>([]);
  error = signal('');

  constructor() {
    this.load();
  }

  async load() {
    try {
      this.appliances.set(await this.api.getAppliances());
      this.manuals.set(await this.api.getManuals());
      this.error.set('');
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }

  manualsOf(appliance: Appliance) {
    return this.manuals().filter(manual => manual.applianceId === appliance.id);
  }

  async remove(appliance: Appliance) {
    if (!confirm(`Delete ${label(appliance)}, its notes and its manuals?`)) {
      return;
    }
    try {
      await this.api.deleteManuals(appliance.id);
      await this.api.deleteAppliance(appliance.id);
      await this.load();
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }
}
