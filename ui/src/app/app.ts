import { Component, signal } from '@angular/core';

import { ApplianceForm } from './appliance-form';
import { ApplianceList } from './appliance-list';
import { Chat } from './chat';

@Component({
  selector: 'app-root',
  imports: [ApplianceForm, ApplianceList, Chat],
  template: `
    <header>
      <h1>
        <svg viewBox="0 0 28 32" aria-hidden="true">
          <path d="M1 8h26M5 4.5h7M5 1h18a4 4 0 0 1 4 4v22a4 4 0 0 1-4 4H5a4 4 0 0 1-4-4V5a4 4 0 0 1 4-4Z" />
          <circle cx="14" cy="19.5" r="7" />
        </svg>
        Home appliance assistant
      </h1>
      <nav>
        <button type="button" [class.active]="tab() === 'chat'" (click)="tab.set('chat')">Chat</button>
        <button type="button" [class.active]="tab() === 'manage'" (click)="tab.set('manage')">Manage</button>
      </nav>
    </header>

    <main [hidden]="tab() !== 'chat'">
      <app-chat />
    </main>

    <main class="manage" [hidden]="tab() !== 'manage'">
      <app-appliance-form #form (saved)="list.load()" />
      <app-appliance-list #list (edit)="form.edit($event)" />
    </main>
  `
})
export class App {
  tab = signal('chat');
}
