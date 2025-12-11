package InternetAddress;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class task9 implements Callable<String> {
    private final static int NUM_THREADS = 4; // 스레드풀 크기
    private String line;
    private static final String BLACKHOLE = "zen.spamhaus.org";

    public task9(String line) {
        this.line = line;
    }

    @Override
    public String call() {
        try {
            int index = line.indexOf(' ');
            if (index == -1) {
                return line; // 공백 없으면 원본 그대로 반환
            }

            String ip = line.substring(0, index);
            String theRest = line.substring(index);

            // 호스트명 조회
            String hostName = getHostName(ip);
            // 스팸 여부 검사
            boolean spam = isSpammer(ip);

            // 스팸이면 SPAM 표시 추가
            if (spam) {
                hostName += " SPAM";
            }
            return hostName + theRest;
        } catch (Exception ex) {
            return line;
        }
    }

    // IP로부터 호스트명 가져오기
    private static String getHostName(String ip) {
        try {
            InetAddress inet = InetAddress.getByName(ip);
            return inet.getHostName();
        } catch (UnknownHostException e) {
            return ip;
        }
    }

    // 스팸 검사
    private static boolean isSpammer(String ip) {
        try {
            InetAddress address = InetAddress.getByName(ip);
            byte[] quad = address.getAddress();

            String query = BLACKHOLE;
            for (byte octet : quad) {
                int unsignedByte = octet < 0 ? octet + 256 : octet;
                query = unsignedByte + "." + query;
            }

            System.out.println("IIIIIIIIIIIIIIIIIIIIIIIIIIII" + InetAddress.getByName(query));
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        List<Future<String>> futures = new ArrayList<>();
        List<String> originalLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream("accesslog_sw_24.txt"), "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                originalLines.add(line);
                task9 task = new task9(line);
                Future<String> future = executor.submit(task);
                futures.add(future);
            }
        } catch (IOException e) {
            System.err.println("파일 읽기 오류: " + e.getMessage());
            executor.shutdown();
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("access_hosts.txt"), "UTF-8"))) {
            for (int i = 0; i < futures.size(); i++) {
                try {
                    String result = futures.get(i).get();
                    bw.write(result);
                    bw.newLine();
                    System.out.println(result);
                } catch (Exception ex) {
                    bw.write(originalLines.get(i));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("파일 쓰기 오류: " + e.getMessage());
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}
