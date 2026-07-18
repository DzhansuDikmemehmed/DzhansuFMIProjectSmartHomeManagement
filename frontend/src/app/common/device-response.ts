export interface DeviceResponse{
  id: string;
  name: string;
  deviceType: string;
  deviceStatus: string;
  manufacturer: string;
  firmwareVersion: string;
  installationDate: string;
  ipAddress: string;
  macAddress: string;
  locationName: string;
  groupNames: string[];
  locationId: string;
  groupIds: string[];
}
