
package app.A;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ANode {

    private int row;
    private int col;
    private List<ANode> neighbors;

    public ANode(int row, int col) {
        this.row = row;
        this.col = col;
        this.neighbors = new ArrayList<>();
    }

    public void addNeighbor(ANode node) {
        neighbors.add(node);
    }


}
