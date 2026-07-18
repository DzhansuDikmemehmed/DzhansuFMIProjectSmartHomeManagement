import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { DeviceGroup } from './device-group';
import { Observable } from 'rxjs';
import { Device } from './device';
@Injectable({
  providedIn: 'root',
})
export class DeviceGroupService {
  private apiUrl = "http://localhost:8080/api/device-groups";
  constructor(private http: HttpClient){}

  getAllGroups(): Observable<DeviceGroup[]>{
    return this.http.get<DeviceGroup[]>(this.apiUrl);
  }

  getDevicesByGroupName(groupName: string): Observable<Device[]>{
    const url = `${this.apiUrl}/by-name?groupName=${encodeURIComponent(groupName)}`;
    return this.http.get<Device[]>(url);
  }
}
