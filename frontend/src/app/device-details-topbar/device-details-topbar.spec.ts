import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeviceDetailsTopbar } from './device-details-topbar';

describe('DeviceDetailsTopbar', () => {
  let component: DeviceDetailsTopbar;
  let fixture: ComponentFixture<DeviceDetailsTopbar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeviceDetailsTopbar]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DeviceDetailsTopbar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
