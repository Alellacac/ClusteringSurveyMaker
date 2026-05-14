import presentation.CtrlPresentation;
import presentation.Server;
import java.io.IOException;

/**
 * @file Main.java 
 * @class Main
 * @brief Main class that is responsible of executing the project
 * 
 * The only purpose of this class is to initiate the presentation controller 
 */
public class Main {
    public static void main(String[] args) {
        // Check if GUI mode is requested
        boolean guiMode = false;
        
        // Parse arguments
        for (String arg : args) {
            if ("--gui".equals(arg) || "gui".equals(arg)) {
                guiMode = true;
                break;
            }
        }
        
        if (guiMode) {
            // Start GUI mode with web server
            try {
                Server server = new Server();
                server.start();
            } catch (IOException e) {
                System.err.println("Failed to start server: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        } else {
            // Start console mode
            CtrlPresentation project = new CtrlPresentation(); 
            project.initiate(); 
        }
    }
}
