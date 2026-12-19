import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ItineraryApiService {

  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api/v1/trips';

  generateItinerary(tripId: string): Observable<{ itineraryJson: string; version: number }> {
    return this.http.post<{ itineraryJson: string; version: number }>(
      `${this.baseUrl}/${tripId}/generate`,
      {}
    );
  }

  generateItineraryWithSelection(tripId: string, body: any): Observable<{ itineraryJson: string; version: number }> {
    return this.http.post<{ itineraryJson: string; version: number }>(
      `${this.baseUrl}/${tripId}/generate/with-selection`,
      body
    );
  }

  modifyItinerary(tripId: string, body: any): Observable<{ itineraryJson: string; version: number }> {
    return this.http.put<{ itineraryJson: string; version: number }>(
      `${this.baseUrl}/${tripId}/itinerary`,
      body
    );
  }
}

