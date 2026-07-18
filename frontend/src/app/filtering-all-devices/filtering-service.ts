import { Injectable } from '@angular/core';
import { signal } from '@angular/core';
@Injectable({
  providedIn: 'root',
})
export class FilteringService {
  search = signal('');
  deviceType = signal<string | null>(null)
  deviceStatus = signal<string | null>(null)

  clear(){
    this.search.set('');
    this.deviceType.set(null);
    this.deviceStatus.set(null);
  }
}
