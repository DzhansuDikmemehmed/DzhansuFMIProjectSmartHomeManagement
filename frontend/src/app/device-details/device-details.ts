import { DeviceResponse } from '../common/device-response';
import { Component, OnInit } from '@angular/core';
import { DeviceDetailsTopbar } from "../device-details-topbar/device-details-topbar";
import { DeviceService } from '../common/device-service';
import { ActivatedRoute, Router } from '@angular/router';
import { DeviceControl } from "../device-control/device-control";

@Component({
  selector: 'app-device-details',
  imports: [DeviceDetailsTopbar, DeviceControl],
  templateUrl: './device-details.html',
  styleUrl: './device-details.css',
})
export class DeviceDetails  implements OnInit{

deviceId !: string;
  device !: DeviceResponse;

  constructor(
    private deviceService: DeviceService,
    private activeRoute: ActivatedRoute
  ){}

  loadDevice(){
    this.deviceService.getDeviceById(this.deviceId)
    .subscribe(d=> {
      this.device = d;
    })
  }
  ngOnInit(){
   const id = this.activeRoute.snapshot.paramMap.get('id');
      if(id){
        this.deviceId = id;
        this.loadDevice();
      } else{
        console.log('No device in rоute!');
      }
  }

}
