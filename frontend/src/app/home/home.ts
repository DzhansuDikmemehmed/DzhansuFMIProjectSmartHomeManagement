import { Component, OnInit } from '@angular/core';
import { DeviceGroup } from './device-group';
import { Device } from './device';
import { DeviceGroupService } from './device-group-service';
import { CommonModule } from '@angular/common';
import { signal } from '@angular/core';
import { MatSlideToggle } from '@angular/material/slide-toggle';
import { MatButtonModule } from "@angular/material/button";
import { MatIcon } from "@angular/material/icon";
import { Topbar } from '../topbar/topbar';
import { QuickActions } from '../quick-actions/quick-actions';
import { DeviceService } from '../common/device-service';
import { AuthService } from '../common/auth-service';
@Component({
  selector: 'app-home',
  imports: [CommonModule, MatSlideToggle, MatButtonModule, MatIcon, Topbar, QuickActions],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit{
  groups= signal<DeviceGroup[]>([]);
  errorMessage=signal<string | null>(null);
  devicesMap = new Map<string, Device>();

 constructor(private groupService: DeviceGroupService,
  private deviceService: DeviceService,
   public authService: AuthService
 ){}

 ngOnInit(): void {
   this.loadAllGroups();
 }
 loadAllGroups(){
  this.groupService.getAllGroups().subscribe({
    next: (groups)=>{
      this.groups.set(groups);
      this.errorMessage.set(null);
       groups.forEach(group => this.loadDevicesForGroup(group));
    }, 
    error: (err)=>{
        this.groups.set([]);
        this.errorMessage.set('No device groups found.');
    }
  })
 }

 loadDevicesForGroup(group: DeviceGroup){
    if(!group.name) return;
    this.groupService.getDevicesByGroupName(group.name).subscribe({
      next: (devices: Device[])=>{
        group.devices = devices.map(d=>{
          if(!this.devicesMap.has(d.id)){
            this.devicesMap.set(d.id, d);
          }
          return this.devicesMap.get(d.id);
        })
          .filter((d): d is Device => d !== undefined);
      },
      error:(err)=>{
               group.devices = [];
        this.errorMessage.set(`Error loading devices for group ${group.name}`);
      console.error(err);
      }
    })
 }
 
 toggleDevice(device: Device){
    if(device.deviceStatus === 'OFFLINE' 
      || device.deviceStatus === 'MAINTENANCE'
      || device.deviceStatus === 'ONLINE'
    ) return;
    const newStatus = 
    device.deviceStatus==='ACTIVE'?
    'INACTIVE': 'ACTIVE'
    this.deviceService.updateDeviceStatus(device.id, newStatus).subscribe({
      next: updatedDevice => device.deviceStatus = updatedDevice.deviceStatus,
      error: err => console.error('Could not update device status', err)
    })
 }

  pauseSpeaker(device: Device) {
    const actualDevice = this.devicesMap.get(device.id);
    if(!actualDevice) return;
    this.toggleDevice(actualDevice);
    console.log('Pause speaker', device.name);
  }

  playSpeaker(device: Device) {
    const actualDevice = this.devicesMap.get(device.id);
    if(!actualDevice) return;
    this.toggleDevice(actualDevice);
    console.log('Play speaker', device.name);
  }

  isDisabled(device: Device): boolean{
    return device.deviceStatus === 'OFFLINE' || device.deviceStatus === 'MAINTENANCE';
  }

  getDeviceIcon(type: string): string {
  switch (type) {
    case 'THERMOSTAT': return 'device_thermostat';
    case 'LIGHT': return 'lightbulb';
    case 'CAMERA': return 'videocam';
    case 'LOCK': return 'lock';
    case 'SMART_PLUG': return 'power';
    case 'SPEAKER': return 'speaker';
    case 'ROBOT_VACUUM': return 'robot_vacuum';
    case 'GARAGE_DOOR': return 'garage';
    default: return 'devices';
  }
}

getIconStatusClass(device: Device): string{
  return device.deviceStatus === 'ACTIVE' ? 'icon-active' : 'icon-inactive';
}
}
