import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class TripApiService {

  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api/v1/trips';

  createTrip(body: any): Observable<any> {
    return this.http.post<any>(this.baseUrl, body);
  }

  getTrip(tripId: string): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/${tripId}`);
  }
}

