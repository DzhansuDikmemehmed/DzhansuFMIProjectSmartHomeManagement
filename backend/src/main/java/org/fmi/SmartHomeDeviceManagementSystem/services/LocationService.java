package org.fmi.SmartHomeDeviceManagementSystem.services;

import org.fmi.SmartHomeDeviceManagementSystem.repositories.LocationRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.location.LocationDTO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

    public List<LocationDTO> getAllLocations(){
        return locationRepository.findAll()
                .stream()
                .map(loc-> new LocationDTO(loc.getLocationId(), loc.getName()))
                .toList();
    }
}
