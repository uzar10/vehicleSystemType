package ir.demisco.cloud.service.business.impl;

import ir.demisco.cloud.model.dto.request.VehicleSystemTipRequestV2;
import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;
import ir.demisco.cloud.model.entity.VehicleSystemTip;
import ir.demisco.cloud.repository.VehicleSystemTipRepository;
import ir.demisco.cloud.service.business.api.VehicleSystemTip_Service;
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
public class VehicleSystemTipImpl implements VehicleSystemTip_Service {

    @Autowired
    private VehicleSystemTipRepository vehicleSystemTipRepository;

    @Override
    public VehicleSystemTipResponseV2 getVehicleSystemTipById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Vehicle system tip ID cannot be null");
        }
        
        Optional<VehicleSystemTipResponseV2> response = vehicleSystemTipRepository.findSystemTipResponseById(id);
        return response.orElseThrow(() -> new EntityNotFoundException("Vehicle system tip not found with id: " + id));
    }

    @Override
    public List<VehicleSystemTipResponseV2> getAllVehicleSystemTip(Boolean isActive) {
        return vehicleSystemTipRepository.findAllSystemTipsResponse(isActive);
    }

    @Override
    public VehicleSystemTipResponseV2 createVehicleSystemTip(VehicleSystemTipRequestV2 vehicleSystemTipRequest) {
        if (vehicleSystemTipRequest == null) {
            throw new IllegalArgumentException("Vehicle system tip request cannot be null");
        }
        
        if (vehicleSystemTipRequest.getName() == null || vehicleSystemTipRequest.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle system tip name cannot be null or empty");
        }
        
        // Check if name already exists
        if (vehicleSystemTipRepository.existsByName(vehicleSystemTipRequest.getName().trim())) {
            throw new IllegalArgumentException("Vehicle system tip with name '" + vehicleSystemTipRequest.getName() + "' already exists");
        }
        
        // Map request to entity
        VehicleSystemTip entity = mapRequestToEntity(vehicleSystemTipRequest);
        
        // Set creation timestamp if not provided
        if (entity.getEffectiveDate() == null) {
            entity.setEffectiveDate(LocalDateTime.now());
        }
        
        // Save entity
        VehicleSystemTip savedEntity = vehicleSystemTipRepository.save(entity);
        
        // Map back to response and return
        return mapEntityToResponse(savedEntity);
    }

    @Override
    public VehicleSystemTipResponseV2 updateVehicleSystemTip(VehicleSystemTipRequestV2 vehicleSystemTipRequest) {
        if (vehicleSystemTipRequest == null) {
            throw new IllegalArgumentException("Vehicle system tip request cannot be null");
        }
        
        if (vehicleSystemTipRequest.getId() == null) {
            throw new IllegalArgumentException("Vehicle system tip ID cannot be null for update operation");
        }
        
        if (vehicleSystemTipRequest.getName() == null || vehicleSystemTipRequest.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle system tip name cannot be null or empty");
        }
        
        // Check if entity exists
        Optional<VehicleSystemTip> existingEntity = vehicleSystemTipRepository.findSystemTipEntityById(vehicleSystemTipRequest.getId());
        if (!existingEntity.isPresent()) {
            throw new EntityNotFoundException("Vehicle system tip not found with id: " + vehicleSystemTipRequest.getId());
        }
        
        // Check if name already exists (excluding current record)
        if (vehicleSystemTipRepository.existsByNameExcludingId(vehicleSystemTipRequest.getName().trim(), vehicleSystemTipRequest.getId())) {
            throw new IllegalArgumentException("Vehicle system tip with name '" + vehicleSystemTipRequest.getName() + "' already exists");
        }
        
        // Update entity
        VehicleSystemTip entity = existingEntity.get();
        updateEntityFromRequest(entity, vehicleSystemTipRequest);
        
        // Save entity
        VehicleSystemTip savedEntity = vehicleSystemTipRepository.save(entity);
        
        // Map back to response and return
        return mapEntityToResponse(savedEntity);
    }

    @Override
    public LocalDate disableVehicleSystemTip(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Vehicle system tip ID cannot be null");
        }
        
        Optional<VehicleSystemTip> entity = vehicleSystemTipRepository.findSystemTipEntityById(id);
        if (!entity.isPresent()) {
            throw new EntityNotFoundException("Vehicle system tip not found with id: " + id);
        }
        
        VehicleSystemTip vehicleSystemTip = entity.get();
        vehicleSystemTip.setDisableDate(LocalDateTime.now());
        
        vehicleSystemTipRepository.save(vehicleSystemTip);
        return LocalDate.from(vehicleSystemTip.getDisableDate());
    }

    // Helper method to map entity to response
    private VehicleSystemTipResponseV2 mapEntityToResponse(VehicleSystemTip entity) {
        VehicleSystemTipResponseV2 response = new VehicleSystemTipResponseV2();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setPriority(entity.getPriority());
        response.setCentralInsuranceCode(entity.getCentralInsuranceCode() != null ? entity.getCentralInsuranceCode().toString() : null);
        
        // Set vehicle type name if available through the relationship
        if (entity.getVehicleSystemType() != null && entity.getVehicleSystemType().getVehicleType() != null) {
            response.setVehicleTypeName(entity.getVehicleSystemType().getVehicleType().getName());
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
        
        return response;
    }

    // Helper method to map request to entity
    private VehicleSystemTip mapRequestToEntity(VehicleSystemTipRequestV2 request) {
        VehicleSystemTip entity = new VehicleSystemTip();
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
    private void updateEntityFromRequest(VehicleSystemTip entity, VehicleSystemTipRequestV2 request) {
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
