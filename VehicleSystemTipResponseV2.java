package ir.demisco.cloud.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleSystemTipResponseV2 {

    private Long id;
    private String name;
    private String centralInsuranceCode;
    private Integer priority;
    private String vehicleTypeName;
    private Date effectiveDate;
    private Date disableDate;
    private boolean active;

}
