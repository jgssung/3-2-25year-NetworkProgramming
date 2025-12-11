package thread;

import java.io.*;

public class DataStreamRW {
    public static void main(String[] args) {
        String filename = "data.txt";

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filename))) {

            dos.writeInt(1);
            dos.writeDouble(1.0);
            dos.writeUTF("abc한밭");
            dos.writeInt(2);
            dos.writeDouble(2.0);
            dos.writeUTF("abc대학");

        } catch (IOException e) {
            e.printStackTrace();
        }

        File file = new File(filename);
        if (file.exists()) {
            long fileSize = file.length();
            System.out.println("파일 크기 = " + fileSize + " bytes");
        } else {
            System.out.println("파일이 존재하지 않음");
        }

        // 3. 데이터 읽기 (DataInputStream)
        try (DataInputStream dis = new DataInputStream(new FileInputStream(filename))) {
            
            System.out.println(dis.readInt());
            System.out.println(dis.readDouble());
            System.out.println(dis.readUTF());
            System.out.println(dis.readInt());
            System.out.println(dis.readDouble());
            System.out.println(dis.readUTF());

        } catch (EOFException e) {
            // 파일 끝에 도달하면 발생하는 예외 처리
        } catch (IOException e) {	
            e.printStackTrace();
        }

    }
}