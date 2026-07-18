import { Component, signal } from '@angular/core';
import { MatFormField } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { DeviceType } from './device-type';
import { MatOption, MatSelect } from '@angular/material/select';
import { DeviceStatus } from './device-status';
import { FilteringService } from './filtering-service';

@Component({
  selector: 'app-filtering-all-devices',
  imports: [MatFormField, MatIcon, MatInputModule, MatSelect, MatOption], 
  templateUrl: './filtering-all-devices.html',
  styleUrl: './filtering-all-devices.css',
})
export class FilteringAllDevices {
 deviceTypes = Object.values(DeviceType);
 deviceStatuses = Object.values(DeviceStatus);
 constructor(public filterService: FilteringService){}
 clearFilters(){
  this.filterService.clear();
 }
 onSearchEnter(event: Event){
  const input = event.target as HTMLInputElement;
  this.filterService.search.set(input.value);
 }
}
