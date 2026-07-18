import { Component } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { RouterLink } from "@angular/router";
import { AuthService } from '../common/auth-service';

@Component({
  selector: 'app-topbar-all-devices',
  imports: [MatIcon, RouterLink],
  templateUrl: './topbar-all-devices.html',
  styleUrl: './topbar-all-devices.css',
})
export class TopbarAllDevices {

  constructor(
    public authService: AuthService
  ){}
}
