package thread;
import java.io.*;
import java.security.*;

public class Chap3_1_2_DigestRunnable implements Runnable {

	private String filename;

	public Chap3_1_2_DigestRunnable(String filename) {

		this.filename = filename;

	}

	@Override

	public void run() {

		try {

			FileInputStream in = new FileInputStream(filename);

			MessageDigest sha = MessageDigest.getInstance("SHA-256");

			DigestInputStream din = new DigestInputStream(in, sha);

			while (din.read() != -1) // 해시 계산을 하기 위해 끝까지읽어라

				; // digestinputstream을 통해서 읽기만 하는데 알아서 계산되서 결과값이 여기에 들어감.

			din.close();

			byte[] digest = sha.digest();

			StringBuilder result = new StringBuilder(filename);

			result.append(": ");

			//result.append(DatatypeConverter.printHexBinary(digest));

			result.append(byteToHex(digest));

			System.out.println(result);

		} catch (IOException ex) {

			System.err.println(ex);

		} catch (NoSuchAlgorithmException ex) {

			System.err.println(ex);

		}

	}

	public static void main(String[] args) {

		String[] temp = {"data.txt", "data.bin", "dataWriter1010.txt"};

		for (String filename : temp) {

 			multiplethread dr = new multiplethread(filename);

			Thread t = new Thread(dr);

			t.start();

		}

	}

	public static String byteToHex(byte[] bytes) {

		StringBuilder sb = new StringBuilder();

		for (byte b : bytes) {

            String st = String.format("%02X", b);

            sb.append(st); 

		}

		

		return sb.toString(); 		

	}

}