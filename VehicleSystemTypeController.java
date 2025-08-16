package ir.demisco.cloud.controller;

import ir.demisco.cloud.model.dto.request.VehicleSystemTypeRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2;
import ir.demisco.cloud.service.business.api.VehicleSystemType_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController("api/vehicle.system.type")
public class VehicleSystemTypeController {

    @Autowired
    private VehicleSystemType_Service vehicleSystemTypeService;

    @GetMapping("/{id}")
    public ResponseEntity<VehicleSystemTypeResponseV2> getSystemTypeById(@PathVariable Long id) {
        VehicleSystemTypeResponseV2 systemTypeResponse = vehicleSystemTypeService.getVehicleSystemTypeById(id);
        return ResponseEntity.ok(systemTypeResponse);
    }

    @GetMapping("/name")
    public ResponseEntity<VehicleSystemTypeResponseV2> getVehicleSystemTypesByName(@RequestParam String name) {
        VehicleSystemTypeResponseV2 systemTypeByName = vehicleSystemTypeService.getVehicleSystemTypeByName(name);
        return ResponseEntity.ok(systemTypeByName);
    }

    @GetMapping
    public ResponseEntity<List<VehicleSystemTypeResponseV2>> getAllVehicleSystemTypes(
            @RequestParam(required = false) Boolean isActive) {
        List<VehicleSystemTypeResponseV2> systemTypes = vehicleSystemTypeService.getAllVehicleSystemTypes(isActive);
        return ResponseEntity.ok(systemTypes);
    }

    @PostMapping
    public ResponseEntity<VehicleSystemTypeResponseV2> createSystemType(@RequestBody VehicleSystemTypeRequestV2 systemType) {
        VehicleSystemTypeResponseV2 createdSystemType = vehicleSystemTypeService.createVehicleSystemType(systemType);
        return new ResponseEntity<>(createdSystemType, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleSystemTypeResponseV2> updateSystemType(
            @PathVariable Long id,
            @RequestBody VehicleSystemTypeRequestV2 systemType) {
        systemType.setId(id);
        VehicleSystemTypeResponseV2 updatedSystemType = vehicleSystemTypeService.updateVehicleSystemType(systemType);
        return ResponseEntity.ok(updatedSystemType);
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<LocalDate> disableSystemType(@PathVariable Long id) {
        LocalDate disableDate = vehicleSystemTypeService.disableVehicleSystemType(id);
        return ResponseEntity.ok(disableDate);
    }

}
