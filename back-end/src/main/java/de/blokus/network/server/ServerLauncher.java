package de.blokus.network.server;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.websocket.server.ServerContainer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.websocket.jsr356.server.deploy.WebSocketServerContainerInitializer;
import org.glassfish.jersey.servlet.ServletContainer;

/**
 * Bootstraps the Jetty server with both the REST API and WebSocket endpoints.
 *
 * @author sdyulger
 */
public class ServerLauncher {

    private static final Logger LOG = Logger.getLogger(ServerLauncher.class.getName());

    private static Server server;

    /**
     * Entry point for manual testing. Starts the server on all interfaces at port 8080.
     *
     * @author sdyulger
     */
    public static void main(String[] args) {
        try {
            startServer("0.0.0.0", 8080);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Server failed to start", e);
        }
    }

    /**
     * Initializes the database, configures Jetty with the Jersey REST servlet and
     * the WebSocket endpoint, then starts the server on the given host and port.
     *
     * @author sdyulger
     */
    public static void startServer(String host, int port) throws Exception {
        DatabaseManager.initialize();
        server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(port);
        connector.setHost("0.0.0.0");
        server.addConnector(connector);

        ServletContextHandler sch = new ServletContextHandler(ServletContextHandler.SESSIONS);
        sch.setContextPath("/");
        server.setHandler(sch);

        ServletHolder servlet = sch.addServlet(ServletContainer.class, "/api/*");
        servlet.setInitOrder(0);
        servlet.setInitParameter("jersey.config.server.provider.packages", "de.blokus.network.server");

        ServerContainer wsContainer = WebSocketServerContainerInitializer.configureContext(sch);
        wsContainer.addEndpoint(WebSocketHandler.class);
        LOG.log(Level.INFO, "Initializing server on 0.0.0.0:{0}", port);
        server.start();
    }
}