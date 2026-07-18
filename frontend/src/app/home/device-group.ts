import { Device } from "./device";
export interface DeviceGroup{
    id: string;
    name: string;
    description: string;
    locationName: string;
    deviceNames: string[];
    devices?: Device[];
}
