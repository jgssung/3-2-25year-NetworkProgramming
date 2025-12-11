package InternetAddress;
import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    // 연결된 모든 클라이언트 핸들러 목록 (쓰레드 안전성을 위해 Vector 사용)
    private static List<ClientHandler> clients = new Vector<>();
    private static final int PORT = 8888; // 포트 번호

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ 서버가 " + PORT + " 포트에서 시작되었습니다. 클라이언트 연결을 기다리는 중...");

            while (true) {
                // 클라이언트 연결 수락
                Socket clientSocket = serverSocket.accept();
                System.out.println("➡️ 새 클라이언트 연결 수락됨: " + clientSocket);

                // 새 클라이언트를 위한 핸들러 스레드 생성
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler); // 목록에 추가
                
                // 스레드 시작
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 모든 클라이언트에게 메시지를 브로드캐스트하는 메서드
    public static void broadcastMessage(String message, ClientHandler sender) {
        // 동기화 블록으로 리스트 접근 시 안전성 확보
        synchronized (clients) {
            System.out.println("📢 메시지 브로드캐스트: " + message);
            for (ClientHandler client : clients) {
                // 메시지를 보낸 클라이언트 자신에게는 전송하지 않음
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    // 클라이언트 연결이 끊어졌을 때 목록에서 제거하는 메서드
    public static void removeClient(ClientHandler client) {
        synchronized (clients) {
            clients.remove(client);
            System.out.println("❌ 클라이언트 연결 끊김. 현재 접속 클라이언트 수: " + clients.size());
        }
    }
}

// 각 클라이언트와의 통신을 처리하는 별도의 스레드 클래스
class ClientHandler implements Runnable {
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        try {
            // 클라이언트에게 출력 스트림
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            // 클라이언트로부터 입력 스트림
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        } catch (IOException e) {
            closeAll();
        }
    }

    @Override
    public void run() {
        String clientMessage;
        try {
            // 클라이언트로부터 메시지를 지속적으로 읽음
            while ((clientMessage = in.readLine()) != null) {
                System.out.println("⬅️ 클라이언트로부터 수신: " + clientMessage);
                
                // 수신된 메시지를 다른 모든 클라이언트에게 브로드캐스트
                Server.broadcastMessage(clientMessage, this);
            }
        } catch (IOException e) {
            // 클라이언트 연결이 예기치 않게 끊겼을 때 처리
            System.out.println("⚠️ 클라이언트와의 통신 오류 또는 연결 끊김: " + clientSocket);
        } finally {
            closeAll();
            Server.removeClient(this); // 서버 목록에서 현재 클라이언트 제거
        }
    }

    // 특정 클라이언트에게 메시지를 보내는 메서드
    public void sendMessage(String message) {
        out.println(message);
    }

    // 리소스 정리
    private void closeAll() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}