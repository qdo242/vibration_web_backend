package vibration.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vibration.web.model.VibrationData;
import vibration.web.service.SignalService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class VibrationController {
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private SignalService service;
    @Autowired
    private SimpMessagingTemplate messagingBroker;

    @Scheduled(fixedRate = 1000)
    public void broadcast() {
        Query q = new Query().with(Sort.by(Sort.Direction.DESC, "created_at")).limit(1);
        VibrationData latest = mongo.findOne(q, VibrationData.class);
        if (latest != null && latest.getSamples() != null) {
            // Ép kiểu (Object) để hết gạch đỏ
            messagingBroker.convertAndSend("/topic/live", (Object) service.process(latest.getSamples()));
        }
    }

    @PostMapping("/command")
    public void cmd(@RequestBody Map<String, Object> body) {
        mongo.save(body, "commands");
    }
}