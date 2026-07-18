import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HomeBeforeLogin } from './home-before-login';

describe('HomeBeforeLogin', () => {
  let component: HomeBeforeLogin;
  let fixture: ComponentFixture<HomeBeforeLogin>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomeBeforeLogin]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HomeBeforeLogin);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
