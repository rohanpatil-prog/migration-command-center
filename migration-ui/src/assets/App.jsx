import { useEffect, useState } from "react";
import axios from "axios";

import ReactFlow, {
    Background,
    Controls
} from "reactflow";

import "reactflow/dist/style.css";

function App() {

    const [nodes, setNodes] = useState([]);
    const [edges, setEdges] = useState([]);

    useEffect(() => {

        fetchGraph();

    }, []);

    async function fetchGraph() {

        try {

            const response = await axios.get(
                "http://localhost:8080/graph"
            );

            setNodes(response.data.nodes);
            setEdges(response.data.edges);

        } catch (error) {

            console.error(
                "Failed to fetch graph",
                error
            );
        }
    }

    return (

        <div
            style={{
                width: "100vw",
                height: "100vh"
            }}
        >

            <ReactFlow
                nodes={nodes}
                edges={edges}
                fitView
            >

                <Background />
                <Controls />

            </ReactFlow>

        </div>
    );
}

export default App;
