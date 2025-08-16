package ir.demisco.cloud.service.business.api;

import ir.demisco.cloud.model.dto.request.VehicleSystemTipRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;

import java.time.LocalDate;
import java.util.List;

public interface VehicleSystemTip_Service {

    VehicleSystemTipResponseV2 getVehicleSystemTipById(Long id);
    List<VehicleSystemTipResponseV2> getAllVehicleSystemTip(Boolean isActive);
    VehicleSystemTipResponseV2 createVehicleSystemTip(VehicleSystemTipRequestV2 vehicleSystemTip);
    VehicleSystemTipResponseV2 updateVehicleSystemTip(VehicleSystemTipRequestV2 vehicleSystemTipDTO);
    LocalDate disableVehicleSystemTip(Long id);

}
