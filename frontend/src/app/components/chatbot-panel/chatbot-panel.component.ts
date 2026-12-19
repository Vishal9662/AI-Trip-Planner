import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatApiService } from '../../services/chat-api.service';

@Component({
  selector: 'app-chatbot-panel',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chatbot-panel.component.html',
  styleUrls: ['./chatbot-panel.component.css']
})
export class ChatbotPanelComponent {

  private chatApi = inject(ChatApiService);

  @Input() trip: any | null = null;
  @Input() itinerary: any | null = null;
  @Output() itineraryChange = new EventEmitter<any>();

  messages: { role: 'user' | 'assistant'; content: string }[] = [];
  input = '';
  loading = false;

  send() {
    if (!this.trip || !this.input.trim()) {
      return;
    }
    const text = this.input.trim();
    this.messages.push({ role: 'user', content: text });
    this.input = '';
    this.loading = true;

    this.chatApi.chat(this.trip.tripId, text).subscribe({
      next: res => {
        this.messages.push({ role: 'assistant', content: res.reply });
        try {
          const updated = JSON.parse(res.itineraryJson);
          this.itineraryChange.emit(updated);
        } catch (e) {
          console.error('Failed to parse itinerary JSON', e);
        }
        this.loading = false;
      },
      error: err => {
        console.error(err);
        this.loading = false;
      }
    });
  }
}


