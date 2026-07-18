import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
export interface LocationDTO{
  locationId: string;
  name: string;
}

@Injectable({
  providedIn: 'root',
})
export class LocationService {
  
  private api = environment.apiUrl + '/api/locations';
  constructor(private http: HttpClient){
  }
  getALlLocations():Observable<LocationDTO[]>{
    return this.http.get<LocationDTO[]>(this.api);
  }
}
