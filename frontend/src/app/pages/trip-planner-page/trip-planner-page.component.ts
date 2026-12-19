import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TripApiService } from '../../services/trip-api.service';
import { ItineraryApiService } from '../../services/itinerary-api.service';
import { ChatApiService } from '../../services/chat-api.service';
import { ItineraryTimelineComponent } from '../../components/itinerary-timeline/itinerary-timeline.component';
import { ChatbotPanelComponent } from '../../components/chatbot-panel/chatbot-panel.component';
import { TravelOptionsPanelComponent } from '../../components/travel-options-panel/travel-options-panel.component';

@Component({
  selector: 'app-trip-planner-page',
  standalone: true,
  imports: [CommonModule, FormsModule, TravelOptionsPanelComponent, ItineraryTimelineComponent, ChatbotPanelComponent],
  templateUrl: './trip-planner-page.component.html',
  styleUrls: ['./trip-planner-page.component.css']
})
export class TripPlannerPageComponent {

  private tripApi = inject(TripApiService);
  private itineraryApi = inject(ItineraryApiService);
  private chatApi = inject(ChatApiService);

  fromLocation = '';
  destination = '';
  fromDate = '';
  toDate = '';
  budgetPreference = 'MEDIUM';
  travelerCount = 1;
  transportPreference = 'FLIGHT';
  accommodationPreference = 'STANDARD';
  activityPreferences: string[] = [];

  trip = signal<any | null>(null);
  itinerary = signal<any | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);
  showPlanner = signal(false);

  hasItinerary = computed(() => !!this.itinerary());

  scrollToPlanner() {
    this.showPlanner.set(true);
    setTimeout(() => {
      const el = document.querySelector('.planner-wrapper');
      if (el) {
        el.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    }, 50);
  }

  createTrip() {
    this.loading.set(true);
    this.error.set(null);
    this.tripApi.createTrip({
      fromLocation: this.fromLocation,
      destination: this.destination,
      fromDate: this.fromDate,
      toDate: this.toDate,
      budgetPreference: this.budgetPreference,
      travelerCount: this.travelerCount,
      transportPreference: this.transportPreference,
      accommodationPreference: this.accommodationPreference,
      activityPreferences: this.activityPreferences
    }).subscribe({
      next: trip => {
        this.trip.set(trip);
        this.loading.set(false);
      },
      error: err => {
        this.error.set('Failed to create trip');
        console.error(err);
        this.loading.set(false);
      }
    });
  }

  generateItinerary() {
    const t = this.trip();
    if (!t) {
      return;
    }
    this.loading.set(true);
    this.itineraryApi.generateItinerary(t.tripId).subscribe({
      next: res => {
        try {
          this.itinerary.set(JSON.parse(res.itineraryJson));
        } catch (e) {
          console.error('Failed to parse itinerary JSON', e);
        }
        this.loading.set(false);
      },
      error: err => {
        this.error.set('Failed to generate itinerary');
        console.error(err);
        this.loading.set(false);
      }
    });
  }

  onItineraryUpdated(updated: any) {
    this.itinerary.set(updated);
  }
}

