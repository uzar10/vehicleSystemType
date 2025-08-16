package ir.demisco.cloud.repository;

import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;
import ir.demisco.cloud.model.entity.VehicleSystemTip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleSystemTipRepository extends JpaRepository<VehicleSystemTip,Long> {

    @Query("SELECT new ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2(st.id, st.name, st.centralInsuranceCode, st.priority, vt.name, " +
           "st.effectiveDate, st.disableDate, " +
           "(st.effectiveDate <= CURRENT_DATE AND (st.disableDate IS NULL OR st.disableDate > CURRENT_DATE))) " +
           "FROM VehicleSystemTip st JOIN st.vehicleSystemType s JOIN s.vehicleType vt " +
           "WHERE s.id = :systemTypeId " +
           "AND (:isActive IS NULL OR (st.effectiveDate <= CURRENT_DATE AND (st.disableDate IS NULL OR st.disableDate > CURRENT_DATE)) = :isActive)")
    List<VehicleSystemTipResponseV2> findSystemTipsBySystemTypeId(@Param("systemTypeId") Long systemTypeId, @Param("isActive") Boolean isActive);

    @Query("SELECT st FROM VehicleSystemTip st WHERE st.vehicleSystemType.id = :systemTypeId")
    List<VehicleSystemTip> findSystemTipEntitiesBySystemTypeId(@Param("systemTypeId") Long systemTypeId);

    // Find all system tips with optional active filter
    @Query("SELECT new ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2(st.id, st.name, st.centralInsuranceCode, st.priority, vt.name, " +
           "st.effectiveDate, st.disableDate, " +
           "(st.effectiveDate <= CURRENT_DATE AND (st.disableDate IS NULL OR st.disableDate > CURRENT_DATE))) " +
           "FROM VehicleSystemTip st JOIN st.vehicleSystemType s JOIN s.vehicleType vt " +
           "WHERE (:isActive IS NULL OR (st.effectiveDate <= CURRENT_DATE AND (st.disableDate IS NULL OR st.disableDate > CURRENT_DATE)) = :isActive)")
    List<VehicleSystemTipResponseV2> findAllSystemTipsResponse(@Param("isActive") Boolean isActive);

    // Find system tip response by ID
    @Query("SELECT new ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2(st.id, st.name, st.centralInsuranceCode, st.priority, vt.name, " +
           "st.effectiveDate, st.disableDate, " +
           "(st.effectiveDate <= CURRENT_DATE AND (st.disableDate IS NULL OR st.disableDate > CURRENT_DATE))) " +
           "FROM VehicleSystemTip st JOIN st.vehicleSystemType s JOIN s.vehicleType vt " +
           "WHERE st.id = :id")
    Optional<VehicleSystemTipResponseV2> findSystemTipResponseById(@Param("id") Long id);

    // Find system tip entity by ID
    @Query("SELECT st FROM VehicleSystemTip st WHERE st.id = :id")
    Optional<VehicleSystemTip> findSystemTipEntityById(@Param("id") Long id);

    // Find system tip entity by name
    @Query("SELECT st FROM VehicleSystemTip st WHERE st.name = :name")
    Optional<VehicleSystemTip> findSystemTipEntityByName(@Param("name") String name);

    // Custom query to check if system tip exists by name (excluding current id for updates)
    @Query("SELECT COUNT(st) > 0 FROM VehicleSystemTip st WHERE st.name = :name AND st.id != :excludeId")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    // Custom query to check if system tip exists by name
    @Query("SELECT COUNT(st) > 0 FROM VehicleSystemTip st WHERE st.name = :name")
    boolean existsByName(@Param("name") String name);

}

