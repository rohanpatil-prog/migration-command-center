import {
  Handle,
  Position
} from "reactflow";

import {
  Tooltip,
  Card,
  CardContent,
  Typography
} from "@mui/material";

export default function CustomNode(
    { data }
) {

  let backgroundColor =
      "#dc2626";

  let tooltipText =
      "Service is DOWN";

  if (
      data.status === "UP"
  ) {

    backgroundColor =
        "#16a34a";

    tooltipText =
        "Service is UP";
  }

  if (
      data.status === "IMPACTED"
  ) {

    backgroundColor =
        "#eab308";

    tooltipText =
        "Service is UP but dependent service is DOWN";
  }

  return (

      <Tooltip
          title={tooltipText}

          arrow
      >

        <Card
            sx={{

              width: 200,

              background:
                  backgroundColor,

              color: "white",

              borderRadius: 3,

              border:
                  "2px solid white",

              boxShadow: 5,

              textAlign: "center",

              cursor: "pointer"
            }}
        >

          <Handle
              type="target"
              position={Position.Top}
          />

          <CardContent>

            <Typography
                variant="subtitle1"

                fontWeight="bold"
            >

              {data.label}

            </Typography>

            <Typography
                variant="caption"
            >

              {data.status}

            </Typography>

          </CardContent>

          <Handle
              type="source"
              position={Position.Bottom}
          />

        </Card>

      </Tooltip>
  );
}