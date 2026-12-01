package api.dto;

public record TurnRequest(Turn direction) {
    public enum Turn { LEFT, RIGHT }
}
