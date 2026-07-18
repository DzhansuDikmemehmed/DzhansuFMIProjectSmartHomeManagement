import { Component } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { DeviceService } from '../common/device-service';
import { Inject } from '@angular/core';
import { MatFormField, MatFormFieldModule, MatLabel } from '@angular/material/form-field';
import { FormsModule } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
@Component({
  selector: 'app-firmware-dialog',
  imports: [MatFormFieldModule, MatInputModule, MatDialogModule, MatButtonModule],
  templateUrl: './firmware-dialog.html',
  styleUrl: './firmware-dialog.css',
})
export class FirmwareDialog {
  newFirmware: string;
  constructor(
     @Inject(MAT_DIALOG_DATA) public data: any,
    private dialogRef: MatDialogRef<FirmwareDialog>,
    private deviceService: DeviceService
  ){
   this.newFirmware = data.currentFirmware;
  }
  save(newVersion: string) {
     if (!newVersion || !newVersion.trim()) {
    console.error('Firmware version cannot be empty');
    return;
  }
    this.deviceService.updateFirmware({
      id: this.data.id,
      newFirmware: newVersion
    }).subscribe({
      next: () => this.dialogRef.close(newVersion),
      error: err => console.error('Failed to update firmware', err)
    });
  }
  close(){
    this.dialogRef.close(false)
  }

}
