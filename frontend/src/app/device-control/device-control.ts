import { AuthService } from './../common/auth-service';
import { Device } from './../home/device';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { DeviceService } from '../common/device-service';
import { MatSlideToggle, MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatAnchor } from "@angular/material/button";
import { Router, RouterLink } from "@angular/router";
import { MatDialog } from '@angular/material/dialog';
import { FirmwareDialog } from '../firmware-dialog/firmware-dialog';
import { UpdateDeviceDialog } from '../update-device-dialog/update-device-dialog';
import { LocationService } from '../common/location-service';
import { DeviceGroupService } from '../home/device-group-service';
import { DeviceUpdateResponse } from '../update-device-dialog/update-response';

@Component({
  selector: 'app-device-control',
  imports: [MatIcon, MatSlideToggleModule, MatAnchor, RouterLink],
  templateUrl: './device-control.html',
  styleUrl: './device-control.css',
})
export class DeviceControl {
  @Input() device!: Device;
  @Output() deviceUpdated = new EventEmitter<void>();
  constructor(
    private deviceService: DeviceService,
    private router: Router,
    private dialog: MatDialog,
    private locationService: LocationService,
    private groupService: DeviceGroupService,
    public authService: AuthService
  ){}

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
   onDelete(id: string){
    this.deviceService.deleteDevice(id).subscribe({
      next: ()=>{
        console.log('Device deleted');
        this.router.navigate(['/api/devices'])
      },
      error: err => console.error(err)
    });
  }

  openFirmwareDialog(){
    const dialogRef = this.dialog.open(FirmwareDialog,{
      data:{
        id: this.device.id,
        currentFirmware: this.device.firmwareVersion
      }
    });
    dialogRef.afterClosed().subscribe(updated =>{
      if(updated){
        this.device.firmwareVersion = updated;
        this.deviceUpdated.emit();
      }
    })
  }

  allLocations: any[] = [];
  allGroups: any[] = [];
  loadLocations(){
    this.locationService.getALlLocations().subscribe(data=>{
      this.allLocations = data;
    })
  }
  loadGroups(){
    this.groupService.getAllGroups().subscribe(data=>{
      this.allGroups = data;
    })
  }
  ngOnInit(){
    this.loadLocations();
    this.loadGroups();
  }
  openUpdateDialog(device: any){
    const dialogRef = this.dialog.open(UpdateDeviceDialog, {
      data:{
        device,
        allLocations: this.allLocations,
        allGroups: this.allGroups
      }
    });
  dialogRef.afterClosed().subscribe(data => {
  if (!data) return;

  const request: DeviceUpdateResponse = {
    id: data.id,
    name: data.name,
    manufacturer: data.manufacturer,
    deviceStatus: data.deviceStatus,
    locationId: data.locationId,
    firmwareVersion: data.firmwareVersion,
    installationDate: data.installationDate,
    groupIds: data.groupIds
  };

  this.deviceService.updateDevice(device.id, request)
    .subscribe(updated => {
      device.name = updated.name;
      device.manufacturer = updated.manufacturer;
      device.deviceStatus = updated.deviceStatus;
      device.locationId = updated.locationId;
      device.groupIds = updated.groupIds;
      device.locationName = updated.locationName;
      device.groupNames = updated.groupNames;
        if (updated.installationDate) {
        device.installationDate = new Date(updated.installationDate);
      } else {
        device.installationDate = null;
      }
      this.deviceUpdated.emit();
    });
});

  }

}
