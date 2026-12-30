package demo.dividend;

import static org.assertj.core.api.Assertions.assertThat;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Starts the app on a free port and connects to it with a real MCP client, as an AI app does. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HoldingMcpTest {
    @LocalServerPort int port;
    @Value("${server.address}") String address; // the address the app listens on, see application.yml
    private McpSyncClient client;

    @BeforeEach
    void connect() {
        String host = address.contains(":") ? "[" + address + "]" : address; // an IPv6 address needs brackets in a url
        client = McpClient.sync(HttpClientStreamableHttpTransport.builder("http://" + host + ":" + port).build()).build();
        client.initialize();
    }

    @AfterEach
    void disconnect() {
        client.close();
    }

    @Test
    void offersOnlyReadOnlyTools() {
        var tools = client.listTools().tools();
        assertThat(tools).extracting(Tool::name).containsExactlyInAnyOrder("list_holdings", "get_holding");
        assertThat(tools).allMatch(tool -> tool.annotations().readOnlyHint());
    }

    @Test
    void returnsTheSameFiguresAsTheApi() {
        CallToolResult result = client.callTool(new CallToolRequest("list_holdings", Map.of()));
        assertThat(result.isError()).isNotEqualTo(true);
        assertThat(result.content().toString()).contains("DEMO-BANK", "480.00", "DEMO-REIT", "90.00");
    }

    @Test
    void tellsTheAgentWhenAnIdIsUnknown() {
        CallToolResult result = client.callTool(new CallToolRequest("get_holding", Map.of("id", 999)));
        assertThat(result.isError()).isTrue();
        assertThat(result.content().toString()).contains("No holding with id 999");
    }
}
