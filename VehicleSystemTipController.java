package ir.demisco.cloud.controller;

import ir.demisco.cloud.model.dto.request.VehicleSystemTipRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;
import ir.demisco.cloud.service.business.api.VehicleSystemTip_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle-system-tip")
public class VehicleSystemTipController {

    @Autowired
    private VehicleSystemTip_Service vehicleSystemTipService;

    @GetMapping("/{id}")
    public ResponseEntity<VehicleSystemTipResponseV2> getVehicleSystemTipById(@PathVariable Long id) {
        VehicleSystemTipResponseV2 response = vehicleSystemTipService.getVehicleSystemTipById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<VehicleSystemTipResponseV2>> getAllVehicleSystemTips(
            @RequestParam(required = false) Boolean isActive) {
        List<VehicleSystemTipResponseV2> responses = vehicleSystemTipService.getAllVehicleSystemTip(isActive);
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<VehicleSystemTipResponseV2> createVehicleSystemTip(@RequestBody VehicleSystemTipRequestV2 request) {
        VehicleSystemTipResponseV2 response = vehicleSystemTipService.createVehicleSystemTip(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleSystemTipResponseV2> updateVehicleSystemTip(
            @PathVariable Long id,
            @RequestBody VehicleSystemTipRequestV2 request) {
        request.setId(id);
        VehicleSystemTipResponseV2 response = vehicleSystemTipService.updateVehicleSystemTip(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<LocalDate> disableVehicleSystemTip(@PathVariable Long id) {
        LocalDate disableDate = vehicleSystemTipService.disableVehicleSystemTip(id);
        return ResponseEntity.ok(disableDate);
    }

}
