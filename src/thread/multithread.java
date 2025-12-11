package thread;

import java.io.*;
import java.security.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Random;

public class multithread implements Runnable {

    private String filename;
    private int threadIndex;
    private static AtomicLong maxElapsedTime = new AtomicLong(0);

    public multithread(String filename, int threadIndex) {
        this.filename = filename;
        this.threadIndex = threadIndex;
    }

    @Override
    public void run() {
        long startTime = System.currentTimeMillis();

        try (FileInputStream in = new FileInputStream(filename)) {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            DigestInputStream din = new DigestInputStream(in, sha);

            while (din.read() != -1)
                ;
            din.close();

            byte[] digest = sha.digest();

        } catch (IOException | NoSuchAlgorithmException ex) {
            System.err.println(ex);
        }

        long endTime = System.currentTimeMillis();
        long elapsed = endTime - startTime;

        maxElapsedTime.updateAndGet(prev -> Math.max(prev, elapsed));

        System.out.println("Thread " + threadIndex + " (" + filename + ") 실행 시간: " + elapsed + " ms");
    }

    // 메인 메서드에서 파일 생성 후 멀티스레드 실행
    public static void main(String[] args) throws IOException {
        int numFiles = 1;
        int maxFileSize = 1024 * 1024; // 1MB
        String[] files = new String[numFiles];

        // 랜덤 파일 생성
        for (int i = 0; i < numFiles; i++) {
            String filename = "randomfile_" + (i + 1) + ".txt";
            files[i] = filename;
            int size = (int) (Math.random() * maxFileSize) + 1; // 1 byte 이상
            createRandomFile(filename, size);
            System.out.println("생성된 파일: " + filename + " (크기: " + size + " bytes)");
        }

        System.out.println("===== 파일 개수: " + numFiles + " =====");
        maxElapsedTime.set(0);

        Thread[] threads = new Thread[numFiles];
        long totalStartTime = System.currentTimeMillis();

        for (int i = 0; i < numFiles; i++) {
            multithread task = new multithread(files[i], i + 1);
            threads[i] = new Thread(task);
            threads[i].start();
        }

        for (int i = 0; i < numFiles; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        long totalEndTime = System.currentTimeMillis();
        System.out.println("멀티스레드 최대 개별 스레드 실행 시간: " + maxElapsedTime.get() + " ms");
        System.out.println("멀티스레드 전체 소요 시간: " + (totalEndTime - totalStartTime) + " ms");

        // 작업 완료 후 파일 삭제
        for (int i = 0; i < numFiles; i++) {
            File file = new File(files[i]);
            if (file.delete()) {
            	continue;
            } else {
                System.err.println("삭제 실패: " + files[i]);
            }
        }
    }

    // 파일 생성 헬퍼 메서드
    private static void createRandomFile(String filename, int size) throws IOException {
        Random rand = new Random();
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            byte[] buffer = new byte[1024];
            int written = 0;
            while (written < size) {
                rand.nextBytes(buffer);
                int toWrite = Math.min(buffer.length, size - written);
                fos.write(buffer, 0, toWrite);
                written += toWrite;
            }
        }
    }
}
