import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TransportOptionDto {
  mode: string;
  provider: string;
  from: string;
  to: string;
  departAt?: string;
  arriveAt?: string;
  durationMinutes?: number;
  priceAmount?: number;
  priceCurrency?: string;
  availability?: string;
  bookingUrl?: string;
}

export interface HotelOptionDto {
  hotelName: string;
  location?: string;
  address?: string;
  pricePerNight?: number;
  currency?: string;
  rating?: string;
  availability?: string;
  provider?: string;
  bookingUrl?: string;
}

export interface TravelSuggestionsResponseDto {
  source: string;
  destination: string;
  date: string;
  travelers: number;
  message: string;
  flights: TransportOptionDto[];
  trains: TransportOptionDto[];
  buses: TransportOptionDto[];
  hotels: HotelOptionDto[];
}

@Injectable({ providedIn: 'root' })
export class TravelOptionsApiService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api/v1';

  getForTrip(tripId: string): Observable<TravelSuggestionsResponseDto> {
    return this.http.get<TravelSuggestionsResponseDto>(`${this.baseUrl}/trips/${tripId}/travel-options`);
  }
}

