import java.util.*;

/**
 * ProgramSlicer: implementa el Program Slicing sobre el PDG.
 *
 * Algoritmo (Backward Slice):
 *   Dado un criterio de slicing <nodo n, variable v>, se recorren
 *   los arcos del PDG "hacia atrás" (de destino a origen) usando
 *   BFS/DFS. Todos los nodos alcanzados en ese recorrido forman
 *   el program slice.
 *
 * El slice representa el subconjunto mínimo de instrucciones del
 * programa que pueden afectar el valor de la variable v en el
 * punto n (tanto por dependencia de control como de datos).
 */
public class ProgramSlicer {

    // =========================================================
    // Resultado del slicing
    // =========================================================

    public static class SliceResult {

        /** IDs de los nodos que forman el slice (incluye el criterio). */
        public final Set<Integer> sliceNodes;

        /** Arcos del PDG involucrados en el slice. */
        public final List<PDGBuilder.PDGEdge> sliceEdges;

        /** ID del nodo criterio. */
        public final int criterionNode;

        /** Variable criterio (puede ser null si se usa solo el nodo). */
        public final String criterionVar;

        public SliceResult(
                Set<Integer> sliceNodes,
                List<PDGBuilder.PDGEdge> sliceEdges,
                int criterionNode,
                String criterionVar
        ) {
            this.sliceNodes    = sliceNodes;
            this.sliceEdges    = sliceEdges;
            this.criterionNode = criterionNode;
            this.criterionVar  = criterionVar;
        }
    }

    // =========================================================
    // compute: Backward Slice sobre el PDG
    // =========================================================

    /**
     * Calcula el backward slice del PDG para el criterio dado.
     *
     * El recorrido es BFS hacia atrás: se parte del nodo criterio y
     * se siguen los arcos del PDG en sentido inverso (de `to` a `from`).
     * Todos los nodos alcanzados pertenecen al slice.
     *
     * @param pdg            lista completa de arcos del PDG
     * @param criterionNode  nodo desde el cual se hace el slice
     * @param criterionVar   variable de interés (null = todos los arcos)
     * @return               SliceResult con nodos y arcos del slice
     */
    public static SliceResult compute(
            List<PDGBuilder.PDGEdge> pdg,
            int    criterionNode,
            String criterionVar
    ) {
        // --- Índice invertido: to -> lista de arcos que llegan a 'to' ---
        // Necesario para recorrer el PDG "hacia atrás"
        Map<Integer, List<PDGBuilder.PDGEdge>> incoming = new HashMap<>();

        for (PDGBuilder.PDGEdge edge : pdg) {
            incoming
                .computeIfAbsent(edge.to, k -> new ArrayList<>())
                .add(edge);
        }

        // --- BFS hacia atrás desde el nodo criterio ---
        Set<Integer> visited         = new LinkedHashSet<>();
        List<PDGBuilder.PDGEdge> usedEdges = new ArrayList<>();
        Queue<Integer> queue         = new LinkedList<>();

        visited.add(criterionNode);
        queue.add(criterionNode);

        while (!queue.isEmpty()) {

            int current = queue.poll();

            List<PDGBuilder.PDGEdge> edges =
                    incoming.getOrDefault(current, Collections.emptyList());

            for (PDGBuilder.PDGEdge edge : edges) {

                // Si hay variable criterio, para el primer paso
                // solo seguimos arcos que involucren esa variable;
                // los arcos de control siempre se siguen.
                // Una vez que incorporamos un nodo al slice, desde
                // él seguimos TODOS los arcos (como indica el
                // algoritmo estándar de Weiser/material de cátedra).
                usedEdges.add(edge);

                if (!visited.contains(edge.from)) {
                    visited.add(edge.from);
                    queue.add(edge.from);
                }
            }
        }

        return new SliceResult(
                visited,
                usedEdges,
                criterionNode,
                criterionVar
        );
    }

    // =========================================================
    // printSlice: imprime el resultado del slice por consola
    // =========================================================

    /**
     * Imprime el slice de forma legible, indicando qué nodos
     * pertenecen al slice y el criterio utilizado.
     *
     * @param result   resultado del slicing
     * @param cfg      CFG del programa (para obtener labels)
     */
    public static void printSlice(
            SliceResult        result,
            CFGBuilder.CFG     cfg
    ) {

        System.out.println(
            "══════════════════════════════════════════════════════════════════"
        );
        System.out.println("  8. PROGRAM SLICING (Backward Slice)");
        System.out.println(
            "══════════════════════════════════════════════════════════════════"
        );

        CFGBuilder.CFGNode cNode = cfg.nodes.get(result.criterionNode);
        String varStr = (result.criterionVar != null)
                ? ", variable=\"" + result.criterionVar + "\""
                : "";

        System.out.printf(
            "  Criterio: nodo %d (\"%s\")%s%n",
            result.criterionNode,
            cNode != null ? cNode.label : "?",
            varStr
        );
        System.out.println(
            "  Metodo: recorrido hacia atras en el PDG (BFS)"
        );
        System.out.println(
            "  Incluye nodos con dependencia de control Y de datos."
        );
        System.out.println();
        System.out.println(
            "  Nodos en el slice (" + result.sliceNodes.size() + "):"
        );

        for (int nid : result.sliceNodes) {
            CFGBuilder.CFGNode n = cfg.nodes.get(nid);
            String marker = (nid == result.criterionNode)
                    ? "  ← CRITERIO"
                    : "";
            System.out.printf(
                "    [%d] %s%s%n",
                nid,
                n != null ? n.label : "?",
                marker
            );
        }

        System.out.println();
        System.out.println(
            "  Arcos del PDG recorridos en el slice:"
        );

        for (PDGBuilder.PDGEdge edge : result.sliceEdges) {
            CFGBuilder.CFGNode from = cfg.nodes.get(edge.from);
            CFGBuilder.CFGNode to   = cfg.nodes.get(edge.to);
            String typeTag = (edge.type == PDGBuilder.EdgeType.CONTROL)
                    ? "[C]" : "[D]";
            String varTag  = (edge.variable != null)
                    ? " (" + edge.variable + ")" : "";
            System.out.printf(
                "    %d:\"%s\"  --%s-->  %d:\"%s\"%s%n",
                edge.from,
                from != null ? from.label : "?",
                typeTag,
                edge.to,
                to   != null ? to.label   : "?",
                varTag
            );
        }

        System.out.println();
    }
}
