import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ToyRobot.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RobotApiTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions place(String json) throws Exception {
        return mvc.perform(put("/api/robot").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions place(int x, int y, String facing) throws Exception {
        return place("{\"x\":" + x + ",\"y\":" + y + ",\"facing\":\"" + facing + "\"}");
    }

    private ResultActions move() throws Exception {
        return mvc.perform(post("/api/robot/move"));
    }

    private ResultActions turn(String direction) throws Exception {
        return mvc.perform(post("/api/robot/turn").contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\":\"" + direction + "\"}"));
    }

    private void expectReport(int x, int y, String facing) throws Exception {
        mvc.perform(get("/api/robot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.x").value(x))
                .andExpect(jsonPath("$.y").value(y))
                .andExpect(jsonPath("$.facing").value(facing));
    }

    private void expectProblem(ResultActions result, int status, String detail) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.detail").value(detail));
    }

    // Examples from PROBLEM.md

    @Test
    void exampleA() throws Exception {
        place(0, 0, "NORTH");
        move();
        expectReport(0, 1, "NORTH");
    }

    @Test
    void exampleB() throws Exception {
        place(0, 0, "NORTH");
        turn("LEFT");
        expectReport(0, 0, "WEST");
    }

    @Test
    void exampleC() throws Exception {
        place(1, 2, "EAST");
        move();
        move();
        turn("LEFT");
        move();
        expectReport(3, 3, "NORTH");
    }

    // Place

    @Test
    void firstPlaceCreatesTheRobotAndLaterPlacesReplaceIt() throws Exception {
        place(0, 0, "NORTH")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.x").value(0))
                .andExpect(jsonPath("$.y").value(0))
                .andExpect(jsonPath("$.facing").value("NORTH"));
        place(4, 4, "WEST").andExpect(status().isOk());
        expectReport(4, 4, "WEST");
    }

    @Test
    void placeOffTheTableIsRejected() throws Exception {
        expectProblem(place(9, 9, "SOUTH"), 422, "Position is off the table");
        expectProblem(place(-1, 0, "SOUTH"), 422, "Position is off the table");
        expectProblem(mvc.perform(get("/api/robot")), 404, "Robot is not on the table");
    }

    @Test
    void placeOffTheTableKeepsPreviousPosition() throws Exception {
        place(0, 0, "NORTH");
        place(5, 0, "NORTH").andExpect(status().isUnprocessableEntity());
        expectReport(0, 0, "NORTH");
    }

    @Test
    void placeAcceptsLowercaseFacing() throws Exception {
        place(2, 2, "south").andExpect(status().isCreated());
        expectReport(2, 2, "SOUTH");
    }

    @Test
    void placeWithMissingFieldsIsRejected() throws Exception {
        expectProblem(place("{\"x\":1,\"facing\":\"NORTH\"}"), 400, "x, y and facing are required");
        expectProblem(place("{\"x\":1,\"y\":1}"), 400, "x, y and facing are required");
    }

    @Test
    void placeWithBadValuesIsRejected() throws Exception {
        place("{\"x\":1,\"y\":1,\"facing\":\"UP\"}").andExpect(status().isBadRequest());
        place("{\"x\":\"a\",\"y\":1,\"facing\":\"NORTH\"}").andExpect(status().isBadRequest());
        place("not json").andExpect(status().isBadRequest());
        mvc.perform(get("/api/robot")).andExpect(status().isNotFound());
    }

    // Move

    @Test
    void moveReturnsNoContent() throws Exception {
        place(0, 0, "NORTH");
        move().andExpect(status().isNoContent()).andExpect(content().string(""));
    }

    @Test
    void moveOffTheTableIsRejectedAndRobotStays() throws Exception {
        place(0, 0, "SOUTH");
        expectProblem(move(), 422, "Robot would fall off the table");
        turn("LEFT");
        move().andExpect(status().isNoContent());
        expectReport(1, 0, "EAST");
    }

    // Turn

    @Test
    void turnRotatesBothWays() throws Exception {
        place(2, 2, "NORTH");
        turn("RIGHT").andExpect(status().isNoContent());
        expectReport(2, 2, "EAST");
        turn("left").andExpect(status().isNoContent());
        expectReport(2, 2, "NORTH");
    }

    @Test
    void turnWithBadDirectionIsRejected() throws Exception {
        place(2, 2, "NORTH");
        turn("SIDEWAYS").andExpect(status().isBadRequest());
        expectProblem(mvc.perform(post("/api/robot/turn").contentType(MediaType.APPLICATION_JSON).content("{}")),
                400, "direction is required (LEFT or RIGHT)");
        expectReport(2, 2, "NORTH");
    }

    // Before placement

    @Test
    void everythingButPlaceIsRejectedBeforePlacement() throws Exception {
        expectProblem(mvc.perform(get("/api/robot")), 404, "Robot is not on the table");
        expectProblem(move(), 404, "Robot is not on the table");
        expectProblem(turn("LEFT"), 404, "Robot is not on the table");
    }

    // Cross-origin clients

    @Test
    void browserClientsFromOtherOriginsAreAllowed() throws Exception {
        mvc.perform(options("/api/robot")
                        .header("Origin", "http://some-web-ui.example")
                        .header("Access-Control-Request-Method", "PUT"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
}
