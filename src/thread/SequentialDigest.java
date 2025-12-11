package thread;

import java.io.*;
import java.security.*;
import java.util.Random;

public class SequentialDigest {

    private static final int NUM_FILES = 1;
    private static final int MAX_FILE_SIZE = 1024 * 1024; // 1MB

    public static void main(String[] args) throws IOException {
        int numFiles = NUM_FILES;
        int maxFileSize = MAX_FILE_SIZE;
        String[] files = new String[numFiles];

        // 랜덤 파일 생성
        System.out.println("===== 파일 생성 중 =====");
        for (int i = 0; i < numFiles; i++) {
            String filename = "sequential_randomfile_" + (i + 1) + ".txt";
            files[i] = filename;
            int size = (int) (Math.random() * maxFileSize) + 1; // 1 byte 이상
            createRandomFile(filename, size);
            System.out.println("생성된 파일: " + filename + " (크기: " + size + " bytes)");
        }

        System.out.println("===== 파일 개수: " + numFiles + " =====");

        long totalStartTime = System.currentTimeMillis();

        // 순차적으로 파일 처리
        for (int i = 0; i < numFiles; i++) {
            long digestTime = singleDigest(files[i], i + 1);
            System.out.println("파일 " + (i + 1) + " (" + files[i] + ") 처리 시간: " + digestTime + " ms");
        }

        long totalEndTime = System.currentTimeMillis();
        System.out.println("순차처리 전체 소요 시간: " + (totalEndTime - totalStartTime) + " ms");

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

    public static long singleDigest(String filename, int fileIndex) {
        long start = System.currentTimeMillis();
        try (FileInputStream in = new FileInputStream(filename)) {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            DigestInputStream din = new DigestInputStream(in, sha);
            while (din.read() != -1);
            din.close();
            byte[] digest = sha.digest();
        } catch (IOException | NoSuchAlgorithmException e) {
            System.err.println(e);
        }
        long end = System.currentTimeMillis();
        return end - start;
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
