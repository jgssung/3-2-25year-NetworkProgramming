package InternetAddress;

import java.io.*;
import java.net.Socket;

public class tracetest {
    public static void main(String[] args) {
        // 전세계 네트워크 전공 서적 실습용 서버 (학교망 차단 회피 목적)
        String host = "gaia.cs.umass.edu";
        int port = 80;

        System.out.println(">>> [" + host + "] 에 접속하여 TRACE 요청을 보냅니다...");

        try (Socket socket = new Socket(host, port)) {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // TRACE 요청 전송
            out.println("TRACE /wireshark-labs/HTTP-wireshark-file1.html HTTP/1.1");
            out.println("Host: " + host);
            out.println(""); // 헤더 끝
            
            System.out.println(">>> 요청 전송 완료. 서버의 응답을 수신합니다.\n");

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String line;
            
            System.out.println("=== Server Response Start ===");
            while ((line = in.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("=== Server Response End ===");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}