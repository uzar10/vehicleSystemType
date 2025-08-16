package ir.demisco.cloud.repository;

import ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2;
import ir.demisco.cloud.model.entity.VehicleSystemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleSystemTypeRepository extends JpaRepository<VehicleSystemType, Long> {

    @Query("SELECT new ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2(s.id, s.name, s.priority, vt.name, s.centralInsuranceCode, " +
           "(s.effectiveDate <= CURRENT_DATE AND (s.disableDate IS NULL OR s.disableDate > CURRENT_DATE)), s.effectiveDate, s.disableDate, null) " +
           "FROM VehicleSystemType s LEFT JOIN s.vehicleType vt " +
           "WHERE (:isActive IS NULL OR (s.effectiveDate <= CURRENT_DATE AND (s.disableDate IS NULL OR s.disableDate > CURRENT_DATE)) = :isActive)")
    List<VehicleSystemTypeResponseV2> findAllSystemTypesDto(@Param("isActive") Boolean isActive);

    @Query("SELECT new ir.demisco.cloud.model.dto.response.VehicleSystemTypeResponseV2(s.id, s.name, s.priority, vt.name, s.centralInsuranceCode, " +
           "(s.effectiveDate <= CURRENT_DATE AND (s.disableDate IS NULL OR s.disableDate > CURRENT_DATE)), s.effectiveDate, s.disableDate, null) " +
           "FROM VehicleSystemType s LEFT JOIN s.vehicleType vt " +
           "WHERE s.id = :id")
    Optional<VehicleSystemTypeResponseV2> findSystemTypeDtoById(@Param("id") Long id);

    @Query("SELECT s FROM VehicleSystemType s WHERE s.id = :id")
    Optional<VehicleSystemType> findSystemTypeEntityById(@Param("id") Long id);

    @Query("SELECT s FROM VehicleSystemType s WHERE s.name = :name")
    Optional<VehicleSystemType> findSystemTypeEntityByName(@Param("name") String name);

    // Custom query to check if system type exists by name (excluding current id for updates)
    @Query("SELECT COUNT(s) > 0 FROM VehicleSystemType s WHERE s.name = :name AND s.id != :excludeId")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    // Custom query to check if system type exists by name
    @Query("SELECT COUNT(s) > 0 FROM VehicleSystemType s WHERE s.name = :name")
    boolean existsByName(@Param("name") String name);

}