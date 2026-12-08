package app.Dijkstra;

import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.util.Map;

@Getter
@Builder
public class DijkstraNode {
    private final String name;

    @Singular 
    private final Map<DijkstraNode, Double> neighbors;
}
