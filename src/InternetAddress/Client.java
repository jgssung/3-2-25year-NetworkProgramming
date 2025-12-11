package InternetAddress;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String SERVER_IP = "127.0.0.1"; // 서버 IP (로컬 테스트 시)
    private static final int SERVER_PORT = 8888; // 서버 포트
    
    public static void main(String[] args) {
        try (
            Socket socket = new Socket(SERVER_IP, SERVER_PORT);
            Scanner scanner = new Scanner(System.in);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            System.out.println("✅ 서버에 연결되었습니다: " + SERVER_IP + ":" + SERVER_PORT);

            // 서버로부터 메시지를 수신할 별도의 스레드 시작
            new Thread(new Listener(in)).start();

            String userInput;
            String clientName;

            System.out.print("사용자 이름을 입력하세요: ");
            clientName = scanner.nextLine();

            // 사용자 입력 루프
            while (true) {
                System.out.print("보낼 메시지 입력 ('exit' 입력 시 종료): ");
                userInput = scanner.nextLine();
                
                if (userInput.equalsIgnoreCase("exit")) {
                    break;
                }

                // 서버로 전송할 메시지 형식 (이름 포함)
                String messageToSend = "[" + clientName + "]: " + userInput;
                
                // 서버로 메시지 전송
                out.println(messageToSend);
                System.out.println("⬆️ 서버로 전송: " + messageToSend);
            }

        } catch (UnknownHostException e) {
            System.err.println("❌ 호스트를 찾을 수 없습니다: " + SERVER_IP);
        } catch (IOException e) {
            System.err.println("❌ 서버 연결 실패 또는 통신 오류.");
            e.printStackTrace();
        }
        System.out.println("프로그램을 종료합니다.");
    }
}

// 서버로부터 메시지를 수신하여 콘솔에 출력하는 Runnable 클래스
class Listener implements Runnable {
    private BufferedReader in;

    public Listener(BufferedReader in) {
        this.in = in;
    }

    @Override
    public void run() {
        String serverMessage;
        try {
            // 서버로부터 메시지를 지속적으로 읽음
            while ((serverMessage = in.readLine()) != null) {
                // 수신된 메시지를 콘솔에 출력
                System.out.println("\n⬇️ 서버로부터 수신: " + serverMessage);
                System.out.print("보낼 메시지 입력 ('exit' 입력 시 종료): "); // 메시지 수신 후 입력 프롬프트 재출력
            }
        } catch (IOException e) {
            // 서버와의 연결이 끊어지면 스레드 종료
            System.out.println("\n❌ 서버 연결이 끊어졌습니다.");
        }
    }
}