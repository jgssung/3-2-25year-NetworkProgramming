package URL;

import java.io.*;
import java.net.*;

public class S73BinarySaver {
	public static void main(String[] args) {
		// for (int i = 0; i < args.length; i++) {
		try {
			// URL root = new URL(args[i]);
			URL root = new URL("https://www.hanbat.ac.kr/images/kor/main/images1.jpg");
			saveBinaryFile(root);
		} catch (MalformedURLException ex) {
			System.err.println(" is not URL I understand.");
		} catch (IOException ex) {
			System.err.println(ex);
		}
	}

	// }

	public static void saveBinaryFile(URL u) throws IOException {
		URLConnection uc = u.openConnection();
		String contentType = uc.getContentType();
		int contentLength = uc.getContentLength();
		System.out.println("contentType=" + contentType + ", length = " + contentLength);

		if (contentType.startsWith("text/") || contentLength == -1) {
			throw new IOException("This is not a binary file.");
		}
		try (InputStream raw = uc.getInputStream()) {
			InputStream in = new BufferedInputStream(raw);
			byte[] data = new byte[contentLength]; //array 만들고 집어넣기
			int offset = 0;
			while (offset < contentLength) {
				int bytesRead = in.read(data, offset, data.length - offset);
				System.out.println("byteToRead = " + bytesRead);
				if (bytesRead == -1)
					break;
				offset += bytesRead;
			}
			if (offset != contentLength) {
				throw new IOException("Only read " + offset + " bytes; Expected " + contentLength + " bytes");
			}
			String filename = u.getFile();
			System.out.println("u.getFile() = " + filename);
			filename = filename.substring(filename.lastIndexOf('/') + 1);
			System.out.println("filename = " + filename);
			
			try (FileOutputStream fout = new FileOutputStream(filename)) {
				fout.write(data); //array에서 file로 집어넣기
				fout.flush();
			}
		}
	}

}
