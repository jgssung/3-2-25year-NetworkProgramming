package socket;

import java.net.*;
import java.io.*;
import java.util.Date;

public class DaytimeServer {

    public final static int PORT = 1310;

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            while (true) {
                try (Socket connection = server.accept()) { // 서버가 여기서 멈춰 있음 - listening
                    Writer out = new OutputStreamWriter(connection.getOutputStream());
                    Date now = new Date();
                    
                    System.out.println("server port = " + connection.getLocalPort() + "remote port = " + connection.getPort());
                    out.write(now.toString() + "\r\n");
                    out.flush();
                    connection.close();
                } catch (IOException ex) {
                    // 연결 처리 중 예외 무시
                }
            }
        } catch (IOException ex) {
            System.err.println(ex);
        }
    }
}
