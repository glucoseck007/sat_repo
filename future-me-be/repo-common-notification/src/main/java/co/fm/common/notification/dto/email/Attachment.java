package co.fm.common.notification.dto.email;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Attachment {
    private String fileName;
    private String base64Content;
}