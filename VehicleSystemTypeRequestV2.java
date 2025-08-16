package ir.demisco.cloud.model.dto.request;

import ir.demisco.cloud.model.dto.response.VehicleSystemTipResponseV2;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleSystemTypeRequestV2 {

    private Long id;
    private String name;
    private Integer priority;
    private String vehicleTypeName;
    private String centralInsuranceCode;
    private boolean active;
    private Date effectiveDate;
    private Date disableDate;
    private List<VehicleSystemTipResponseV2> tips;

    }
