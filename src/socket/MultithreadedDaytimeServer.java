package socket;

import java.net.*;
import java.io.*;
import java.util.Date;

public class MultithreadedDaytimeServer {
	public final static int PORT = 8026;

	public static void main(String[] args) {
		try (ServerSocket server = new ServerSocket(PORT)) {
			while (true) {
				try {
					Socket connection = server.accept(); // 리턴되는 소켓이 생겼는데 얘를 스레드에 집어넣음
					Thread task = new DaytimeThread(connection);
					task.start();
				} catch (IOException ex) {
				}
			}
		} catch (IOException ex) {
			System.err.println("Couldn't start server");
		}
	}

	private static class DaytimeThread extends Thread {
		private Socket connection;

		DaytimeThread(Socket connection) {
			this.connection = connection;
		}

		@Override
		public void run() {
			try {
				Writer out = new OutputStreamWriter(connection.getOutputStream());
				Date now = new Date();
				out.write(now.toString() + "\r\n");
				out.flush();
			} catch (IOException ex) {
				System.err.println(ex);
			} finally {
				try {
					connection.close();
				} catch (IOException e) {
					// ignore;
				}
			}
		}
	}
}