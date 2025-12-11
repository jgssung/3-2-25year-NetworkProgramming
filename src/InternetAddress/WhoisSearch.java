package InternetAddress;

import java.io.*;
import java.net.Socket;

public class WhoisSearch {
    public static void main(String[] args) {
        String host = "whois.kr"; // 도메인 정보를 관리하는 KISA 서버
        int port = 43;            // WHOIS 프로토콜 표준 포트
        String domain = "hanbat.ac.kr"; // 조회할 도메인

        System.out.println(">>> " + host + " 서버 포트 " + port + "로 접속을 시도합니다...");

        try (Socket socket = new Socket(host, port)) {
            // 1. 서버로 데이터 전송 (Write)
            // WHOIS 프로토콜은 도메인 이름을 보내고 줄바꿈(\r\n)을 하면 요청이 끝납니다.
            OutputStream out = socket.getOutputStream();
            String query = domain + "\r\n"; // 뒤에 \r\n 필수
            out.write(query.getBytes());
            out.flush();
            
            System.out.println(">>> '" + domain + "' 조회 요청 전송 완료. 결과를 기다립니다.\n");

            // 2. 서버로부터 데이터 수신 (Read) 및 출력
            // 한글 깨짐 방지를 위해 UTF-8 혹은 EUC-KR 인코딩 설정 (보통 UTF-8 사용)
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            
            String line;
            System.out.println("=== [WHOIS 도메인 등록 정보] ===");
            while ((line = in.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("================================");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}