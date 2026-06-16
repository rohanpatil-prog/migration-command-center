import { useEffect, useState } from "react";

import axios from "axios";

import ReactFlow, {
  Background,
  Controls,
  MarkerType
} from "reactflow";

import dagre from "dagre";

import CustomNode from "./CustomNode";

import {

  Card,
  CardContent,
  Typography,
  Divider,
  Alert,
  Button,
  Chip,
  Stack

} from "@mui/material";

import "reactflow/dist/style.css";

const dagreGraph =
    new dagre.graphlib.Graph();

dagreGraph.setDefaultEdgeLabel(
    () => ({})
);

const nodeWidth = 220;

const nodeHeight = 70;

function getLayoutedElements(
    nodes,
    edges
) {

  dagreGraph.setGraph({

    rankdir: "TB",

    nodesep: 40,

    ranksep: 80
  });

  nodes.forEach((node) => {

    dagreGraph.setNode(
        node.id,
        {
          width: nodeWidth,
          height: nodeHeight
        }
    );
  });

  edges.forEach((edge) => {

    dagreGraph.setEdge(
        edge.source,
        edge.target
    );
  });

  dagre.layout(dagreGraph);

  nodes.forEach((node) => {

    const nodeWithPosition =
        dagreGraph.node(node.id);

    node.position = {

      x:
          nodeWithPosition.x
          - nodeWidth / 2,

      y:
          nodeWithPosition.y
          - nodeHeight / 2
    };
  });

  return {
    nodes,
    edges
  };
}

function App() {

  const [nodes, setNodes] =
      useState([]);

  const [edges, setEdges] =
      useState([]);

  const [selectedNode,
      setSelectedNode] =
      useState(null);

  const nodeTypes = {

    custom: CustomNode
  };

  useEffect(() => {

    fetchGraph();

    const interval = setInterval(
        fetchGraph,
        2000
    );

    return () =>
        clearInterval(interval);

  }, []);

  async function fetchGraph() {

    try {

      const response =
          await axios.get(
              "http://localhost:8080/graph"
          );

      const styledEdges =
          response.data.edges.map(
              (edge) => ({

                ...edge,

                animated: true,

                style: {

                  stroke: "#94a3b8",

                  strokeWidth: 3
                },

                markerEnd: {
                  type:
                      MarkerType.ArrowClosed
                }
              })
          );

      const styledNodes =
          response.data.nodes.map(
              (node) => ({

                ...node,

                type: "custom"
              })
          );

      const layouted =
          getLayoutedElements(
              styledNodes,
              styledEdges
          );

      setNodes(
          layouted.nodes
      );

      setEdges(
          layouted.edges
      );

    } catch (error) {

      console.error(
          "Failed to fetch graph",
          error
      );
    }
  }

  function getStatusColor(status) {

    if (status === "UP") {

      return "success";
    }

    if (status === "IMPACTED") {

      return "warning";
    }

    return "error";
  }

  return (

      <div
          style={{
            width: "100vw",
            height: "100vh",
            background: "#0f172a",
            position: "relative"
          }}
      >

        <ReactFlow
            nodes={nodes}
            edges={edges}
            nodeTypes={nodeTypes}
            fitView

            defaultEdgeOptions={{
              zIndex: 1000
            }}

            onNodeClick={(
                event,
                node
            ) => {

              setSelectedNode(node);
            }}
        >

          <Background />

          <Controls />

        </ReactFlow>

        {
            selectedNode && (

                <div
                    style={{

                      position: "absolute",

                      top: 20,

                      right: 20,

                      zIndex: 2000
                    }}
                >

                  <Card
                      sx={{

                        width: 380,

                        background:
                            "#111827",

                        color: "white",

                        borderRadius: 4,

                        boxShadow: 10,

                        border:
                            "1px solid #374151"
                      }}
                  >

                    <CardContent>

                      <Stack
                          direction="row"

                          justifyContent=
                              "space-between"

                          alignItems="center"
                      >

                        <Typography
                            variant="h5"

                            fontWeight="bold"
                        >

                          Service Details

                        </Typography>

                        <Chip

                            label={
                              selectedNode
                                  .data
                                  .status
                            }

                            color={
                              getStatusColor(
                                  selectedNode
                                      .data
                                      .status
                              )
                            }
                        />

                      </Stack>

                      <Divider
                          sx={{
                            background:
                                "#374151",

                            marginTop: 2,

                            marginBottom: 2
                          }}
                      />

                      <Typography
                          variant="body1"

                          sx={{
                            marginBottom: 2
                          }}
                      >

                        <strong>
                          Service Name:
                        </strong>

                        <br />

                        {
                            selectedNode
                                .data
                                .label
                        }

                      </Typography>

                      <Typography
                          variant="body1"
                      >

                        <strong>
                          Runtime Status:
                        </strong>

                      </Typography>

                      {
                          selectedNode.data
                              .status ===
                          "UP"
                              &&
                          (
                              <Alert
                                  severity=
                                      "success"

                                  sx={{
                                    marginTop: 1
                                  }}
                              >

                                Service is healthy
                                and registered
                                in Eureka

                              </Alert>
                          )
                      }

                      {
                          selectedNode.data
                              .status ===
                          "DOWN"
                              &&
                          (
                              <Alert
                                  severity=
                                      "error"

                                  sx={{
                                    marginTop: 1
                                  }}
                              >

                                Service is DOWN
                                and unavailable

                              </Alert>
                          )
                      }

                      {
                          selectedNode.data
                              .status ===
                          "IMPACTED"
                              &&
                          (
                              <Alert
                                  severity=
                                      "warning"

                                  sx={{
                                    marginTop: 1
                                  }}
                              >

                                Service is UP
                                but dependency
                                service is DOWN

                              </Alert>
                          )
                      }

                      <Button
                          variant="contained"

                          color="error"

                          fullWidth

                          sx={{
                            marginTop: 3
                          }}

                          onClick={() =>
                              setSelectedNode(
                                  null
                              )
                          }
                      >

                        Close

                      </Button>

                    </CardContent>

                  </Card>

                </div>
            )
        }

      </div>
  );
}

export default App;
