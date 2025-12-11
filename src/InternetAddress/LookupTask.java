package InternetAddress;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.net.*;

public class LookupTask implements Callable<String> {
    private final static int NUM_THREADS = 4; // threadpool num
    private String line;

    public LookupTask(String line) {
        this.line = line;
    }

    @Override
    public String call() {
        try {
            // IP 주소와 나머지 부분 분리
            int index = line.indexOf(' ');
            if (index == -1) {
                return line; // 공백이 없으면 그대로 반환
            }
            
            String address = line.substring(0, index); // substring -> 0 ~ space -1
            String theRest = line.substring(index); // space ~ end
            String hostname = InetAddress.getByName(address).getHostName(); 
            return hostname + theRest;// if exist hostname, update
        } catch (Exception ex) {
            return line; // don't have hostname
        }
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        Queue<LogEntry> results = new LinkedList<>();
        
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream("accesslog_sw_24.txt"), "UTF-8"))) {
            for (String entry = in.readLine(); entry != null; entry = in.readLine()) {
                LookupTask task = new LookupTask(entry);
                Future<String> future = executor.submit(task);
                LogEntry result = new LogEntry(entry, future);
                results.add(result);
            }
        } catch (IOException ex) {
            System.err.println("Error reading file: " + ex.getMessage());
            executor.shutdown();
            return;
        }

        // 결과 출력. Future.get()이 준비될 때까지 블로킹됨
        for (LogEntry result : results) {
            try {
                System.out.println(result.future.get());
            } catch (InterruptedException | ExecutionException ex) {
                System.out.println(result.original);
            }
        }
        
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
        }
    }

    private static class LogEntry {
        String original;
        Future<String> future;

        LogEntry(String original, Future<String> future) {
            this.original = original;
            this.future = future;
        }
    }
}
