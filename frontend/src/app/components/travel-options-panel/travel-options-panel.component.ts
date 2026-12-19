import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, inject, signal } from '@angular/core';
import { TravelOptionsApiService, TravelSuggestionsResponseDto, TransportOptionDto, HotelOptionDto } from '../../services/travel-options-api.service';
import { ItineraryApiService } from '../../services/itinerary-api.service';

type TabKey = 'flights' | 'trains' | 'buses' | 'hotels';

@Component({
  selector: 'app-travel-options-panel',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './travel-options-panel.component.html',
  styleUrls: ['./travel-options-panel.component.css']
})
export class TravelOptionsPanelComponent implements OnChanges {

  private api = inject(TravelOptionsApiService);
  private itineraryApi = inject(ItineraryApiService);

  @Input() tripId: string | null = null;
  @Output() itineraryChange = new EventEmitter<any>();

  loading = signal(false);
  error = signal<string | null>(null);
  data = signal<TravelSuggestionsResponseDto | null>(null);
  activeTab = signal<TabKey>('flights');
  selectedTransport = signal<TransportOptionDto | null>(null);
  selectedHotel = signal<HotelOptionDto | null>(null);
  saving = signal(false);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['tripId'] && this.tripId) {
      this.refresh();
    }
  }

  refresh() {
    if (!this.tripId) return;
    this.loading.set(true);
    this.error.set(null);
    this.api.getForTrip(this.tripId).subscribe({
      next: res => {
        this.data.set(res);
        this.loading.set(false);
      },
      error: err => {
        console.error(err);
        this.error.set('Failed to load real-time options.');
        this.loading.set(false);
      }
    });
  }

  setTab(tab: TabKey) {
    this.activeTab.set(tab);
  }

  formatDuration(mins?: number) {
    if (!mins && mins !== 0) return '—';
    const h = Math.floor(mins / 60);
    const m = mins % 60;
    if (h <= 0) return `${m}m`;
    if (m === 0) return `${h}h`;
    return `${h}h ${m}m`;
  }

  formatPrice(amount?: number, currency?: string) {
    if (amount == null) return '—';
    const c = currency || '';
    return `${amount} ${c}`.trim();
  }

  selectTransport(option: TransportOptionDto) {
    this.selectedTransport.set(option);
  }

  selectHotel(option: HotelOptionDto) {
    this.selectedHotel.set(option);
  }

  confirmSelection() {
    if (!this.tripId || !this.selectedTransport()) {
      return;
    }
    this.saving.set(true);
    const body = {
      transport: this.selectedTransport(),
      hotel: this.selectedHotel()
    };
    this.itineraryApi.generateItineraryWithSelection(this.tripId, body).subscribe({
      next: res => {
        try {
          const parsed = JSON.parse(res.itineraryJson);
          this.itineraryChange.emit(parsed);
        } catch (e) {
          console.error('Failed to parse itinerary JSON from selection generate', e);
        }
        this.saving.set(false);
      },
      error: err => {
        console.error(err);
        this.error.set('Failed to generate itinerary from selection.');
        this.saving.set(false);
      }
    });
  }
}

