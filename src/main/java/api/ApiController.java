package api;

import api.RobotExceptions.InvalidRequestException;
import api.dto.PlaceRequest;
import api.dto.RobotPosition;
import api.dto.TurnRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/robot")
public class ApiController {
    private final ApiService apiService;

    public ApiController(ApiService apiService) {
        this.apiService = apiService;
    }

    @GetMapping
    public RobotPosition report() {
        return apiService.report();
    }

    @PutMapping
    public ResponseEntity<RobotPosition> place(@RequestBody PlaceRequest request) {
        if (request.x() == null || request.y() == null || request.facing() == null) {
            throw new InvalidRequestException("x, y and facing are required");
        }

        boolean created = apiService.place(request.x(), request.y(), request.facing());
        return ResponseEntity.status(created ? HttpStatus.CREATED : HttpStatus.OK)
                .body(apiService.position());
    }

    @PostMapping("/move")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void move() {
        apiService.move();
    }

    @PostMapping("/turn")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void turn(@RequestBody TurnRequest request) {
        if (request.direction() == null) {
            throw new InvalidRequestException("direction is required (LEFT or RIGHT)");
        }
        apiService.turn(request.direction());
    }
}
