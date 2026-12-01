package api.dto;

import Enum.Direction;

public record PlaceRequest(Integer x, Integer y, Direction facing) {
}
