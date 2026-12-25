import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-root',
  template: `
    <header>
      <h1>Home appliance assistant</h1>
      <nav>
        <button type="button" [class.active]="tab() === 'chat'" (click)="tab.set('chat')">Chat</button>
        <button type="button" [class.active]="tab() === 'manage'" (click)="tab.set('manage')">Manage</button>
      </nav>
    </header>

    <main [hidden]="tab() !== 'chat'"></main>

    <main [hidden]="tab() !== 'manage'"></main>
  `
})
export class App {
  tab = signal('chat');
}
