import { Component, OnInit , Input} from '@angular/core';
import { DeviceResponse } from '../common/device-response';
import { DeviceService } from '../common/device-service';
import { ActivatedRoute, Router } from '@angular/router';
import { MatIcon } from '@angular/material/icon';
@Component({
  selector: 'app-device-details-topbar',
  imports: [MatIcon],
  templateUrl: './device-details-topbar.html',
  styleUrl: './device-details-topbar.css',
})
export class DeviceDetailsTopbar{
   @Input() device?: DeviceResponse;
  constructor(
    private router: Router
  ){}

  goBack(){
    this.router.navigate(['/api/devices']);
  }
}
