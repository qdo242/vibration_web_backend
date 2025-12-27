package vibration.web.model;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "measurements")
public class VibrationData {
    @Id
    private String id;
    private List<Map<String, Integer>> samples; // Trích xuất mảng [{z: 1}, {z: 2}]
    @Field("created_at")
    private Date createdAt;
}