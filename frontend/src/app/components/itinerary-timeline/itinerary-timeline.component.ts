import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';

@Component({
  selector: 'app-itinerary-timeline',
  standalone: true,
  imports: [CommonModule, DragDropModule],
  templateUrl: './itinerary-timeline.component.html',
  styleUrls: ['./itinerary-timeline.component.css']
})
export class ItineraryTimelineComponent {

  @Input() itinerary: any | null = null;
  @Input() trip: any | null = null;
  @Output() itineraryChange = new EventEmitter<any>();

  drop(event: CdkDragDrop<any[]>) {
    if (!this.itinerary?.days || event.previousIndex === event.currentIndex) {
      return;
    }
    const days = [...this.itinerary.days];
    moveItemInArray(days, event.previousIndex, event.currentIndex);

    // Recalculate day numbers and dates based on the earliest date
    const parsedDates = days
      .map(d => new Date(d.date))
      .filter(d => !isNaN(d.getTime()));
    const base = parsedDates.length
      ? new Date(Math.min(...parsedDates.map(d => d.getTime())))
      : null;

    days.forEach((day, i) => {
      day.dayNumber = i + 1;
      if (base) {
        const newDate = new Date(base);
        newDate.setDate(base.getDate() + i);
        day.date = newDate.toISOString().slice(0, 10);
      }
    });

    const updated = { ...this.itinerary, days };
    this.itineraryChange.emit(updated);
  }
}
