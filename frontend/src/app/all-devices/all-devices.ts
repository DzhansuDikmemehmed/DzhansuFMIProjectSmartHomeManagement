import { Component, effect, ViewChild } from '@angular/core';
import { DeviceService } from '../common/device-service';
import { MatTableDataSource, MatHeaderCell, MatCell, MatTable, MatColumnDef, MatCellDef, MatHeaderCellDef, MatHeaderRowDef, MatHeaderRow, MatRowDef, MatTableModule } from '@angular/material/table';
import { DeviceResponse } from '../common/device-response';
import { MatIcon } from "@angular/material/icon";
import { MatSort } from '@angular/material/sort';
import { MatPaginator } from '@angular/material/paginator';
import { FilteringService } from '../filtering-all-devices/filtering-service';
import { RouterLink } from "@angular/router";
import { MatAnchor } from "@angular/material/button";
import { TopbarAllDevices } from '../topbar-all-devices/topbar-all-devices';
import { FilteringAllDevices } from '../filtering-all-devices/filtering-all-devices';

@Component({
  selector: 'app-all-devices',
  imports: [ MatTableModule,
  RouterLink,
  MatAnchor,
  AllDevices,
  TopbarAllDevices,
  FilteringAllDevices, MatIcon, MatPaginator],
  templateUrl: './all-devices.html',
  styleUrl: './all-devices.css',
})
export class AllDevices {

   displayedColumns = [
    'name',
    'deviceType',
    'id',
    'manufacturer',
    'installationDate',
    'deviceStatus',
    'viewDevice'
  ];
  dataSource = new MatTableDataSource<DeviceResponse>([]);
  constructor(private deviceService: DeviceService,
          private filterService: FilteringService
  ){
      this.loadDevices();

    effect(() => {
    const search = this.filterService.search();
    const type = this.filterService.deviceType();
    const status = this.filterService.deviceStatus();

    this.applyFilters(search, type, status);
    });
  }
  @ViewChild(MatPaginator) paginator !: MatPaginator
  ngAfterViewInit(){
    this.dataSource.paginator = this.paginator;
  }
 

  applyFilters(search: string, type: string | null, status: string | null){
    this.dataSource.filterPredicate = (device : DeviceResponse)=>{
      const matchSearch = 
      device.name.toLowerCase().includes(search.toLowerCase()) ||
      device.id.toString().includes(search) ||
      device.manufacturer.toLowerCase().includes(search.toLowerCase());
      const matchType = type ? device.deviceType === type : true;
      const matchStatus = status ? device.deviceStatus === status : true;
      return matchSearch && matchType && matchStatus;
    }
      this.dataSource.filter = Math.random().toString();
  }

  loadDevices(){
    this.deviceService.getAllDevices().subscribe(devices=>{
      this.dataSource.data = devices;
    })
  }

  getDeviceIcon(type: string){
    switch(type){
      case 'CAMERA': return 'videocam';
      case 'LIGHT': return 'lightbulb';
      case 'LOCK': return 'lock';
      case 'THERMOSTAT': return 'device_thermostat';
      case 'SENSOR': return 'sensors';
      default: return 'devices_other';
    }
  }
}
