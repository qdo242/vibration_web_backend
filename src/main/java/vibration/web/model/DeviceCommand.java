package vibration.web.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "commands")
public class DeviceCommand {
    @Id
    private String id;
    private String type;      // START_MEASURE, SET_MODE, STOP
    private String value;     // AUTO, MANUAL
    private boolean processed = false;
    private LocalDateTime timestamp = LocalDateTime.now();
}