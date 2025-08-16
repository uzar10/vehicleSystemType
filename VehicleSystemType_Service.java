package ir.demisco.cloud.service.business.api;

import ir.demisco.cloud.model.dto.request.VehicleSystemTypeRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2;

import java.time.LocalDate;
import java.util.List;

public interface VehicleSystemType_Service {

     VehicleSystemTypeResponseV2 getVehicleSystemTypeById(Long id);

     VehicleSystemTypeResponseV2 getVehicleSystemTypeByName(String name);

     List<VehicleSystemTypeResponseV2> getAllVehicleSystemTypes(Boolean isActive);

     VehicleSystemTypeRequestV2 createVehicleSystemType(VehicleSystemTypeRequestV2 vehicleSystemTypeDTO);

     VehicleSystemTypeRequestV2 updateVehicleSystemType(VehicleSystemTypeRequestV2 vehicleSystemTypeDTO);

     LocalDate disableVehicleSystemType(Long id);

}
