export interface DeviceCreateResponse{
  name: string;                     
  deviceType: string;                 
  manufacturer: string;               
  deviceStatus: string;              
  locationId?: string | null;        
  firmwareVersion?: string | null;   
  ipAddress: string;                 
  macAddress: string;                
  installationDate?: string | null;  
  groupIds: string[];  
}