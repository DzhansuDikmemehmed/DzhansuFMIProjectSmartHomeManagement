import { Device } from '../home/device';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { DeviceResponse } from './device-response';
import { DeviceUpdateResponse } from '../update-device-dialog/update-response';
import { DeviceCreateResponse } from './device-create-response';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class DeviceService {
  
  private api = environment.apiUrl + '/api/devices';

  constructor(private http: HttpClient){}

  getAllDevices(){
    return this.http.get<DeviceResponse[]>(this.api);
  }

  getDeviceById(id: string){
    return this.http.get<DeviceResponse>(`${this.api}/${id}`)
  }

  updateDeviceStatus(id: string, status: 'ACTIVE' | 'INACTIVE' ){
    return this.http.patch<DeviceResponse>(`${this.api}/${id}/status`, null, {
      params: {deviceStatus: status}
    });
  }

  deleteDevice(id: string){
    return this.http.delete<void>(`${this.api}/${id}`);
  }

  updateFirmware(body: {id: string; newFirmware: string}){
    return this.http.patch<DeviceResponse>(`${this.api}/${body.id}/update-firmware`, body)
  }

  updateDevice(id: string, deviceUpdateResponse: DeviceUpdateResponse){
    return this.http.put<DeviceResponse>(`${this.api}/${id}`, deviceUpdateResponse);
  }

  addDevice(deviceCreateResponse: DeviceCreateResponse){
    return this.http.post<DeviceResponse>(`${this.api}`, deviceCreateResponse);
  }
}
