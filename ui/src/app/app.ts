import { Component, signal } from '@angular/core';

import { ApplianceForm } from './appliance-form';
import { ApplianceList } from './appliance-list';
import { Chat } from './chat';

@Component({
  selector: 'app-root',
  imports: [ApplianceForm, ApplianceList, Chat],
  template: `
    <header>
      <h1>Home appliance assistant</h1>
      <nav>
        <button type="button" [class.active]="tab() === 'chat'" (click)="tab.set('chat')">Chat</button>
        <button type="button" [class.active]="tab() === 'manage'" (click)="tab.set('manage')">Manage</button>
      </nav>
    </header>

    <main [hidden]="tab() !== 'chat'">
      <app-chat />
    </main>

    <main [hidden]="tab() !== 'manage'">
      <app-appliance-form #form (saved)="list.load()" />
      <app-appliance-list #list (edit)="form.edit($event)" />
    </main>
  `
})
export class App {
  tab = signal('chat');
}
