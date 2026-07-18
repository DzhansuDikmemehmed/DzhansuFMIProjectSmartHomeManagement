import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TopbarAllDevices } from './topbar-all-devices';

describe('TopbarAllDevices', () => {
  let component: TopbarAllDevices;
  let fixture: ComponentFixture<TopbarAllDevices>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopbarAllDevices]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TopbarAllDevices);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
