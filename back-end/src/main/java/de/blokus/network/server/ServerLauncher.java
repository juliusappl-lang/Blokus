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

    public static void main(String[] args){

        //Create a server instance on port 8080
        Server server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(8080);
        connector.setHost("0.0.0.0");
        server.addConnector(connector);
        
        //Webservice
        ServletContextHandler sch = new ServletContextHandler(ServletContextHandler.SESSIONS);
        sch.setContextPath("/");
        server.setHandler(sch);

        //REST API setup
        ServletHolder servlet = sch.addServlet(ServletContainer.class, "/api/*");
        servlet.setInitOrder(0);
        servlet.setInitParameter("jersey.config.server.provider.packages", "de.blokus.network.server");

        try{
            //WebSockets setup
            //This initializes the container required for @ServerEndpoint classes
            //deprecated method, see if replacement needed
            ServerContainer wsContainer = WebSocketServerContainerInitializer.configureContext(sch);

            //TO DO - register specific WebSocket classes:
            //ws.Container.addEndpoint(GameWebSocket.class);

            //Server start
            System.out.println("Initializing new server on port 8080");
            server.start();
            System.out.println("Server is live at http://localhost:8080/api");
            server.join();

        } catch (Exception e){
            System.out.println("Server start failed, due to: " + e.getMessage());
            e.printStackTrace();
        }

    }
}