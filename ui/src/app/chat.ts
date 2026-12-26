import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService, Source } from './api.service';

interface Message {
  from: 'user' | 'agent' | 'error';
  text: string;
  sources: Source[];
}

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html'
})
export class Chat {
  private api = inject(ApiService);

  examples = [
    'Which appliances are still under warranty?',
    'How do I clean the filter of a dishwasher?',
    'My washing machine shows an error code. What should I do?',
    'What did I note about my washing machine, and is it still under warranty?'
  ];

  conversationId = crypto.randomUUID();
  messages = signal<Message[]>([]);
  text = signal('');
  waiting = signal(false);

  newConversation() {
    this.conversationId = crypto.randomUUID();
    this.messages.set([]);
  }

  async send(text: string) {
    this.add('user', text);
    this.text.set('');
    this.waiting.set(true);
    try {
      const answer = await this.api.ask(this.conversationId, text);
      this.add('agent', answer.text, this.onePerPage(answer.sources));
    } catch {
      this.add('error', 'No answer. Please try again.');
      this.text.set(text);
    }
    this.waiting.set(false);
  }

  link(source: Source) {
    return `/manuals/${source.applianceId}/${source.file}#page=${source.page}`;
  }

  private onePerPage(sources: Source[]) {
    const links = sources.map(source => this.link(source));
    return sources.filter((source, index) => links.indexOf(this.link(source)) === index);
  }

  private add(from: Message['from'], text: string, sources: Source[] = []) {
    this.messages.update(messages => [...messages, { from, text, sources }]);
  }
}
