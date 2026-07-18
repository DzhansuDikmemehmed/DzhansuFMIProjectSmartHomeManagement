export interface DeviceUpdateResponse{
  id: string;
  name: string;
  manufacturer: string;
  deviceStatus: string;
  firmwareVersion: string;
  installationDate: string;
  locationId: string;
  groupIds: string[];
}
