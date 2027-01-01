package org.example.phoneintelligenceassistant.configuration;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.service.tool.ToolProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 49. Our side of the plug.
 * <p>
 * It is switched on only when reports.folder is set in application.properties.
 * Without it, the app starts normally, and you don't need Node.js.
 */
@Configuration
@ConditionalOnProperty("reports.folder")
public class McpConfig {

    @Bean(destroyMethod = "close")
    McpClient filesClient(@Value("${reports.folder}") String folder) {

        McpTransport transport = StdioMcpTransport.builder()
                .command(command(folder))
                .logEvents(true)
                .build();

        return DefaultMcpClient.builder()
                .key("files")
                .transport(transport)
                .build();
    }

    @Bean
    ToolProvider toolProvider(McpClient filesClient) {
        // The other side offers 14 tools. We let only one through.
        return McpToolProvider.builder()
                .mcpClients(filesClient)
                .filterToolNames("write_file")
                .build();
    }

    private static List<String> command(String folder) {
        List<String> command = new ArrayList<>();
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            command.addAll(List.of("cmd", "/c"));
        }
        command.addAll(List.of("npx", "-y", "@modelcontextprotocol/server-filesystem", folder));
        return command;
    }

}
