import { Component } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { Inject } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule, DateAdapter, MAT_DATE_LOCALE } from '@angular/material/core';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-update-device-dialog',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatDatepickerModule,
    MatNativeDateModule,
  ],
  templateUrl: './update-device-dialog.html',
  styleUrls: ['./update-device-dialog.css'],
  providers: [
    { provide: MAT_DATE_LOCALE, useValue: 'en-GB' },
  ]
})
export class UpdateDeviceDialog {
  form: FormGroup;
    statuses = ["ACTIVE", "INACTIVE", "MAINTENANCE", "OFFLINE", "ONLINE"];
    VALID_TRANSITIONS:{[key: string]: string[]} = {
      INACTIVE: ["ACTIVE", "INACTIVE"],
      ACTIVE: ["OFFLINE", "MAINTENANCE", "INACTIVE", "ACTIVE"],
      OFFLINE: ["ONLINE", "OFFLINE"],
      ONLINE: ["OFFLINE", "ACTIVE", "ONLINE"],
      MAINTENANCE: ["ACTIVE", "MAINTENANCE"]
    }
  constructor(
    @Inject(MAT_DIALOG_DATA) public data: any,
    private dialogRef: MatDialogRef<UpdateDeviceDialog>,
    private fb: FormBuilder
  ) {
    this.form = this.fb.group({
      id: [data.device.id],
      name: [data.device.name],
      manufacturer: [data.device.manufacturer],
      deviceStatus: [data.device.deviceStatus],
      locationId: [data.device.locationId],
      firmwareVersion: [data.device.firmwareVersion],
      installationDate: [data.device.installationDate ? new Date(data.device.installationDate) : null],
      groupIds: [data.device.groupIds]
    });
  }

  validateStatus(current: string, next:string): string | null{
    const allowed = this.VALID_TRANSITIONS[current] || [];
    if(allowed.includes(next)) return null;
     if (current === "INACTIVE" && next === "MAINTENANCE") {
      return "Cannot switch directly from INACTIVE to MAINTENANCE";
  }
      return `Invalid transition: ${current} → ${next}`;
  }

  save() {
    const value = { ...this.form.value };
    const current = this.data.device.deviceStatus;
    const next = value.deviceStatus;
    const error = this.validateStatus(current, next);
    if(error){
      alert(error);
      return;
    }

    if (value.installationDate instanceof Date) {
    const year = value.installationDate.getFullYear();
    const month = (value.installationDate.getMonth() + 1).toString().padStart(2, '0');
    const day = value.installationDate.getDate().toString().padStart(2, '0');
    value.installationDate = `${year}-${month}-${day}`; 
  }
    this.dialogRef.close(value);
  }

  cancel() {
    this.dialogRef.close();
  }
}
