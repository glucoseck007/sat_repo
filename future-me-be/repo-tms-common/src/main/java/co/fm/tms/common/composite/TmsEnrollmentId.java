package co.fm.tms.common.composite;

import lombok.*;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TmsEnrollmentId implements Serializable {
    private String account;
    private String tmsClass;
}
