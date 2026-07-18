export interface DeviceGetResponse{
  id: string;
  name: string;
  manufacturer: string;
  deviceStatus: string;
  firmwareVersion: string;
  installationDate: string;

  locationId: string;
  locationName: string; 

  groupIds: string[];
  groupNames: string[]; 
}
