import { Routes } from '@angular/router';
import { Home } from './home/home';
import { NotFound } from './not-found/not-found';
import { Layout } from './layout/layout';
import { AllDevices } from './all-devices/all-devices';
import { DeviceDetails } from './device-details/device-details';
import { AddDevice } from './add-device/add-device';
import { HomeBeforeLogin } from './home-before-login/home-before-login';
import { Register } from './register/register';
import { Login } from './login/login';
import { ForgotPassword } from './forgot-password/forgot-password';
import { GoogleCallback } from './google-callback/google-callback';

export const routes: Routes = [
  { path: '', component: HomeBeforeLogin },
  { path: 'auth/register', component: Register },
  { path: 'auth/login', component: Login},
  {path: 'auth/forgot-password', component: ForgotPassword},
  {path: 'auth/google/callback', component: GoogleCallback},
  {
    path: '',
    component: Layout,
    children: [
      { path: 'home', component: Home },
      { path: 'api/devices', component: AllDevices },
      { path: 'api/devices/add-device', component: AddDevice },
      { path: 'api/devices/:id', component: DeviceDetails },
    ]
  },

  { path: '**', component: NotFound },
];

