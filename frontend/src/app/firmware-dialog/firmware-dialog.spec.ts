import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FirmwareDialog } from './firmware-dialog';

describe('FirmwareDialog', () => {
  let component: FirmwareDialog;
  let fixture: ComponentFixture<FirmwareDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FirmwareDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FirmwareDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
