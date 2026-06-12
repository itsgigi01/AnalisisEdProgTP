import java.util.*;

/**
 * PDGBuilder: construye el Program Dependence Graph (PDG).
 *
 * El PDG es la unión del CDG (Control Dependence Graph) y el DDG
 * (Data Dependence Graph). Según el material de cátedra, el PDG
 * combina ambas relaciones de dependencia en un único grafo que
 * luego se utiliza para realizar el Program Slicing.
 *
 * Cada arco del PDG tiene un tipo que indica su origen:
 *   - CONTROL: proviene del CDG
 *   - DATA:    proviene del DDG
 */
public class PDGBuilder {

    // =========================================================
    // Tipo de arco en el PDG
    // =========================================================

    public enum EdgeType {
        CONTROL,  // dependencia de control (del CDG)
        DATA      // dependencia de datos    (del DDG)
    }

    // =========================================================
    // Arco del PDG
    // =========================================================

    public static class PDGEdge {

        /** Nodo origen (predecesor en la dependencia). */
        public final int from;

        /** Nodo destino (el que depende de `from`). */
        public final int to;

        /** Tipo de dependencia: CONTROL o DATA. */
        public final EdgeType type;

        /**
         * Variable involucrada en una dependencia de datos,
         * null para dependencias de control.
         */
        public final String variable;

        public PDGEdge(int from, int to, EdgeType type, String variable) {
            this.from     = from;
            this.to       = to;
            this.type     = type;
            this.variable = variable;
        }

        @Override
        public String toString() {
            String varStr = (variable != null) ? " (" + variable + ")" : "";
            return from + " -[" + type + "]-> " + to + varStr;
        }
    }

    // =========================================================
    // build: combina CDG + DDG en el PDG
    // =========================================================

    /**
     * Construye el PDG a partir de los arcos del CDG y del DDG.
     *
     * @param cdg  lista de arcos de control  [from, to]
     * @param ddg  lista de arcos de datos    DDGEdge{from, to, variable}
     * @return     lista de arcos del PDG
     */
    public static List<PDGEdge> build(
            List<int[]>   cdg,
            List<DDGEdge> ddg
    ) {
        List<PDGEdge> pdg = new ArrayList<>();

        // --- Arcos de control (del CDG) ---
        for (int[] edge : cdg) {
            pdg.add(new PDGEdge(
                    edge[0],
                    edge[1],
                    EdgeType.CONTROL,
                    null
            ));
        }

        // --- Arcos de datos (del DDG) ---
        for (DDGEdge edge : ddg) {
            pdg.add(new PDGEdge(
                    edge.from,
                    edge.to,
                    EdgeType.DATA,
                    edge.variable
            ));
        }

        return pdg;
    }
}
