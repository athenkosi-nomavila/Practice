package api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/")
public class ApiController {
    @Autowired
    private ApiService apiService;

    @PostMapping("/command")
    public ResponseEntity<String> command(@RequestBody(required = false) String command) {
        return ResponseEntity.ok(apiService.execute(command == null ? "" : command));
    }

    @GetMapping("/report")
    public ResponseEntity<String> report() {
        if (!apiService.isRobotOnTable()) {
            return ResponseEntity.badRequest().body("Robot is not on the table");
        }
        return ResponseEntity.ok(apiService.report());
    }

    @PostMapping("/place")
    public ResponseEntity<String> placeRobot(@RequestBody String command) {
        ApiService.Result result = apiService.placeRobot(command);
        if (result == ApiService.Result.OFF_TABLE) {
            return ResponseEntity.badRequest().body("Position is off the table");
        }
        if (result == ApiService.Result.INVALID) {
            return ResponseEntity.badRequest().body("Invalid command");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(apiService.report());
    }

    @PostMapping("/turn")
    public ResponseEntity<String> turnRobot(@RequestBody String command) {
        if (apiService.changeDirection(command) != ApiService.Result.OK) {
            return ResponseEntity.badRequest().body("Robot is not on the table");
        }
        return ResponseEntity.ok(apiService.report());
    }

    @PostMapping("/move")
    public ResponseEntity<String> moveRobot() {
        ApiService.Result result = apiService.moveRobot();
        if (result == ApiService.Result.OFF_TABLE) {
            return ResponseEntity.badRequest().body("Robot would fall off the table");
        }
        if (result == ApiService.Result.INVALID) {
            return ResponseEntity.badRequest().body("Robot is not on the table");
        }
        return ResponseEntity.ok(apiService.report());
    }
}
