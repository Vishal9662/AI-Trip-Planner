import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ChatApiService {

  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api/v1/trips';

  chat(tripId: string, message: string): Observable<{ reply: string; itineraryJson: string; itineraryVersion: number }> {
    return this.http.post<{ reply: string; itineraryJson: string; itineraryVersion: number }>(
      `${this.baseUrl}/${tripId}/chat`,
      { message }
    );
  }
}

