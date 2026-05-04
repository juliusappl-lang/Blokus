//@author sdyulger
package de.blokus.network.server;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.glassfish.jersey.servlet.ServletContainer;
import org.eclipse.jetty.websocket.jsr356.server.deploy.WebSocketServerContainerInitializer;
import javax.websocket.server.ServerContainer;

public class ServerLauncher {

    private static Server server;

    // For manual testing
    public static void main(String[] args) {
        try {
            startServer("0.0.0.0", 8080);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   //To start the server from NetworkManager, creates the Database if it doesn't already exist
    public static void startServer(String host, int port) throws Exception {
        DatabaseManager.initialize();
        server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(port);
        connector.setHost(host);
        server.addConnector(connector);
        
        ServletContextHandler sch = new ServletContextHandler(ServletContextHandler.SESSIONS);
        sch.setContextPath("/");
        server.setHandler(sch);

        // REST API setup
        ServletHolder servlet = sch.addServlet(ServletContainer.class, "/api/*");
        servlet.setInitOrder(0);
        servlet.setInitParameter("jersey.config.server.provider.packages", "de.blokus.network.server");

        try{
            ServerContainer wsContainer = WebSocketServerContainerInitializer.configureContext(sch);
            // wsContainer.addEndpoint(GameWebSocket.class);
              System.out.println("Initializing server on " + host + ":" + port);
            server.start();
        } catch(Exception e){
            throw new Exception("Sever start failed: "  +e.getMessage());
        }
    }
}