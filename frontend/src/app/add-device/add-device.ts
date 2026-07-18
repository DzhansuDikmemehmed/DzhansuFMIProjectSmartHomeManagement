import { LocationService } from './../common/location-service';
import { Component, OnInit } from '@angular/core';
import { DeviceService } from '../common/device-service';
import { DeviceGroupService } from '../home/device-group-service';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';

@Component({
  selector: 'app-add-device',
  imports: [ CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatDatepickerModule,
    MatNativeDateModule,],
  templateUrl: './add-device.html',
  styleUrl: './add-device.css',
})
export class AddDevice implements OnInit{
  deviceTypes = ["LOCK", "SENSOR", "LIGHT", "SPEAKER", "CAMERA"];
  statuses = ["ACTIVE", "INACTIVE", "MAINTENANCE", "OFFLINE", "ONLINE"];
  form!: FormGroup;
  allLocations: any[] = [];
  allGroups: any[] = [];

  constructor(
    private fb: FormBuilder,
    private deviceService: DeviceService,
    private locationService: LocationService,
    private groupService: DeviceGroupService,
    private router: Router
  ){}

  loadLists(){
    this.locationService.getALlLocations().subscribe(data=> this.allLocations = data);
    this.groupService.getAllGroups().subscribe(data=> this.allGroups = data);
  }

  ngOnInit(): void {
    this.loadLists();

    this.form = this.fb.group({
      name: ['', Validators.required],
      deviceType: ['', Validators.required],
      manufacturer: ['', Validators.required],
      deviceStatus: ['', Validators.required],
      locationId: [null],
      firmwareVersion: [''],
      ipAddress: ['', Validators.required],
      macAddress: ['', Validators.required],
      installationDate: [null],
      groupIds: [[]]
    })
  }

  save() {
    if(this.form.invalid){
      alert('Please fill all required fields')
      return;
    }

    const value = {...this.form.value};

    if(value.installationDate instanceof Date){
      const y = value.installationDate.getFullYear();
      const m = (value.installationDate.getMonth() + 1).toString().padStart(2, '0');
      const d = value.installationDate.getDate().toString().padStart(2, '0');
      value.installationDate = `${y}-${m}-${d}`;
    }
    this.deviceService.addDevice(value).subscribe({
      next: () => {
        alert("Device successfully added");
        this.router.navigate(['/api/devices'])
      },
      error: err=> {
        console.error(err);
        alert("Failed to create device.");
      }
    })
  }
  cancel(){
    this.form.reset();
    this.router.navigate(['/api/devices']);
  }
 
}
