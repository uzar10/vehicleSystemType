package ir.demisco.cloud.service.business.impl;

import ir.demisco.cloud.model.dto.request.VehicleSystemTypeRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;
import ir.demisco.cloud.model.entity.VehicleSystemType;
import ir.demisco.cloud.repository.VehicleSystemTypeRepository;
import ir.demisco.cloud.repository.VehicleSystemTipRepository;
import ir.demisco.cloud.service.business.api.VehicleSystemType_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class VehicleSystemTypeServiceImpl implements VehicleSystemType_Service {

    @Autowired
    private VehicleSystemTypeRepository vehicleSystemTypeRepository;
    
    @Autowired
    private VehicleSystemTipRepository vehicleSystemTipRepository;

    @Override
    public VehicleSystemTypeResponseV2 getVehicleSystemTypeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Vehicle system type ID cannot be null");
        }
        
        Optional<VehicleSystemTypeResponseV2> response = vehicleSystemTypeRepository.findSystemTypeDtoById(id);
        return response.orElseThrow(() -> new EntityNotFoundException("Vehicle system type not found with id: " + id));
    }

    @Override
    public VehicleSystemTypeResponseV2 getVehicleSystemTypeByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle system type name cannot be null or empty");
        }
        
        Optional<VehicleSystemType> entity = vehicleSystemTypeRepository.findSystemTypeEntityByName(name.trim());
        if (entity.isPresent()) {
            return mapEntityToResponse(entity.get());
        }
        throw new EntityNotFoundException("Vehicle system type not found with name: " + name);
    }

    @Override
    public List<VehicleSystemTypeResponseV2> getAllVehicleSystemTypes(Boolean isActive) {
        return vehicleSystemTypeRepository.findAllSystemTypesDto(isActive);
    }

    @Override
    public VehicleSystemTypeRequestV2 createVehicleSystemType(VehicleSystemTypeRequestV2 vehicleSystemTypeRequest) {
        if (vehicleSystemTypeRequest == null) {
            throw new IllegalArgumentException("Vehicle system type request cannot be null");
        }
        
        if (vehicleSystemTypeRequest.getName() == null || vehicleSystemTypeRequest.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle system type name cannot be null or empty");
        }
        
        // Check if name already exists
        if (vehicleSystemTypeRepository.existsByName(vehicleSystemTypeRequest.getName().trim())) {
            throw new IllegalArgumentException("Vehicle system type with name '" + vehicleSystemTypeRequest.getName() + "' already exists");
        }
        
        // Map request to entity
        VehicleSystemType entity = mapRequestToEntity(vehicleSystemTypeRequest);
        
        // Set creation timestamp if not provided
        if (entity.getEffectiveDate() == null) {
            entity.setEffectiveDate(LocalDateTime.now());
        }
        
        // Save entity
        VehicleSystemType savedEntity = vehicleSystemTypeRepository.save(entity);
        
        // Map back to request and return
        return mapEntityToRequest(savedEntity);
    }

    @Override
    public VehicleSystemTypeRequestV2 updateVehicleSystemType(VehicleSystemTypeRequestV2 vehicleSystemTypeRequest) {
        if (vehicleSystemTypeRequest == null) {
            throw new IllegalArgumentException("Vehicle system type request cannot be null");
        }
        
        if (vehicleSystemTypeRequest.getId() == null) {
            throw new IllegalArgumentException("Vehicle system type ID cannot be null for update operation");
        }
        
        if (vehicleSystemTypeRequest.getName() == null || vehicleSystemTypeRequest.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle system type name cannot be null or empty");
        }
        
        // Check if entity exists
        Optional<VehicleSystemType> existingEntity = vehicleSystemTypeRepository.findSystemTypeEntityById(vehicleSystemTypeRequest.getId());
        if (!existingEntity.isPresent()) {
            throw new EntityNotFoundException("Vehicle system type not found with id: " + vehicleSystemTypeRequest.getId());
        }
        
        // Check if name already exists (excluding current record)
        if (vehicleSystemTypeRepository.existsByNameExcludingId(vehicleSystemTypeRequest.getName().trim(), vehicleSystemTypeRequest.getId())) {
            throw new IllegalArgumentException("Vehicle system type with name '" + vehicleSystemTypeRequest.getName() + "' already exists");
        }
        
        // Update entity
        VehicleSystemType entity = existingEntity.get();
        updateEntityFromRequest(entity, vehicleSystemTypeRequest);
        
        // Save entity
        VehicleSystemType savedEntity = vehicleSystemTypeRepository.save(entity);
        
        // Map back to request and return
        return mapEntityToRequest(savedEntity);
    }

    @Override
    public LocalDate disableVehicleSystemType(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Vehicle system type ID cannot be null");
        }
        
        Optional<VehicleSystemType> entity = vehicleSystemTypeRepository.findSystemTypeEntityById(id);
        if (!entity.isPresent()) {
            throw new EntityNotFoundException("Vehicle system type not found with id: " + id);
        }
        
        VehicleSystemType vehicleSystemType = entity.get();
        vehicleSystemType.setDisableDate(LocalDateTime.now());
        
        vehicleSystemTypeRepository.save(vehicleSystemType);
        return LocalDate.from(vehicleSystemType.getDisableDate());
    }

    // Helper method to map entity to response
    private VehicleSystemTypeResponseV2 mapEntityToResponse(VehicleSystemType entity) {
        VehicleSystemTypeResponseV2 response = new VehicleSystemTypeResponseV2();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setPriority(entity.getPriority());
        response.setCentralInsuranceCode(entity.getCentralInsuranceCode() != null ? entity.getCentralInsuranceCode().toString() : null);
        
        // Set vehicle type name if available
        if (entity.getVehicleType() != null) {
            response.setVehicleTypeName(entity.getVehicleType().getName());
        }
        
        // Set dates
        if (entity.getEffectiveDate() != null) {
            response.setEffectiveDate(Date.from(entity.getEffectiveDate().atZone(ZoneId.systemDefault()).toInstant()));
        }
        if (entity.getDisableDate() != null) {
            response.setDisableDate(Date.from(entity.getDisableDate().atZone(ZoneId.systemDefault()).toInstant()));
        }
        
        // Calculate active status
        boolean isActive = entity.getEffectiveDate() != null && 
                          entity.getEffectiveDate().isBefore(LocalDateTime.now()) &&
                          (entity.getDisableDate() == null || entity.getDisableDate().isAfter(LocalDateTime.now()));
        response.setActive(isActive);
        
        // Implement tips list - fetch all active tips for this system type
        List<VehicleSystemTipResponseV2> tips = vehicleSystemTipRepository.findSystemTipsBySystemTypeId(entity.getId(), true);
        response.setTips(tips);
        
        return response;
    }

    // Helper method to map entity to request
    private VehicleSystemTypeRequestV2 mapEntityToRequest(VehicleSystemType entity) {
        VehicleSystemTypeRequestV2 request = new VehicleSystemTypeRequestV2();
        request.setId(entity.getId());
        request.setName(entity.getName());
        request.setPriority(entity.getPriority());
        request.setCentralInsuranceCode(entity.getCentralInsuranceCode() != null ? entity.getCentralInsuranceCode().toString() : null);
        
        // Set vehicle type name if available
        if (entity.getVehicleType() != null) {
            request.setVehicleTypeName(entity.getVehicleType().getName());
        }
        
        // Set dates
        if (entity.getEffectiveDate() != null) {
            request.setEffectiveDate(Date.from(entity.getEffectiveDate().atZone(ZoneId.systemDefault()).toInstant()));
        }
        if (entity.getDisableDate() != null) {
            request.setDisableDate(Date.from(entity.getDisableDate().atZone(ZoneId.systemDefault()).toInstant()));
        }
        
        // Calculate active status
        boolean isActive = entity.getEffectiveDate() != null && 
                          entity.getEffectiveDate().isBefore(LocalDateTime.now()) &&
                          (entity.getDisableDate() == null || entity.getDisableDate().isAfter(LocalDateTime.now()));
        request.setActive(isActive);
        
        // Implement tips list - fetch all active tips for this system type
        List<VehicleSystemTipResponseV2> tips = vehicleSystemTipRepository.findSystemTipsBySystemTypeId(entity.getId(), true);
        request.setTips(tips);
        
        return request;
    }

    // Helper method to map request to entity
    private VehicleSystemType mapRequestToEntity(VehicleSystemTypeRequestV2 request) {
        VehicleSystemType entity = new VehicleSystemType();
        entity.setName(request.getName());
        entity.setPriority(request.getPriority());
        
        if (request.getCentralInsuranceCode() != null) {
            try {
                entity.setCentralInsuranceCode(Integer.valueOf(request.getCentralInsuranceCode()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid central insurance code format");
            }
        }
        
        // Set effective date to current time if not provided
        if (request.getEffectiveDate() != null) {
            entity.setEffectiveDate(request.getEffectiveDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        } else {
            entity.setEffectiveDate(LocalDateTime.now());
        }
        
        // Set disable date if provided
        if (request.getDisableDate() != null) {
            entity.setDisableDate(request.getDisableDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        
        return entity;
    }

    // Helper method to update entity from request
    private void updateEntityFromRequest(VehicleSystemType entity, VehicleSystemTypeRequestV2 request) {
        entity.setName(request.getName());
        entity.setPriority(request.getPriority());
        
        if (request.getCentralInsuranceCode() != null) {
            try {
                entity.setCentralInsuranceCode(Integer.valueOf(request.getCentralInsuranceCode()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid central insurance code format");
            }
        }
        
        // Update dates if provided
        if (request.getEffectiveDate() != null) {
            entity.setEffectiveDate(request.getEffectiveDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        if (request.getDisableDate() != null) {
            entity.setDisableDate(request.getDisableDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
    }
}