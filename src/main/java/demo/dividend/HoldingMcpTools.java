package demo.dividend;

import demo.dividend.HoldingApi.HoldingView;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/**
 * The tools an AI agent can use, at /mcp. HoldingController is the door for programs; this is the door for AI agents.
 * Both call the same HoldingService, so the business rules exist once.
 * Read only on purpose: an agent cannot add or change anything here.
 */
@Component
public class HoldingMcpTools {
    private final HoldingService service;

    public HoldingMcpTools(HoldingService service) {
        this.service = service;
    }

    // The agent chooses a tool by reading its description, so write it as clearly as for a new colleague
    @McpTool(name = "list_holdings",
            description = "List every stock in the portfolio with its id, units, total cost, dividends received and yield on cost in percent.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<HoldingView> listHoldings() {
        return service.list();
    }

    @McpTool(name = "get_holding",
            description = "Get one stock of the portfolio by its id. Call list_holdings first if you do not know the id.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public HoldingView getHolding(@McpToolParam(description = "The id from list_holdings", required = true) long id) {
        return service.get(id);
    }
}
