import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FilteringAllDevices } from './filtering-all-devices';

describe('FilteringAllDevices', () => {
  let component: FilteringAllDevices;
  let fixture: ComponentFixture<FilteringAllDevices>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FilteringAllDevices]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FilteringAllDevices);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
