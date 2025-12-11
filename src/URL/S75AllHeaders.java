package URL;

import java.io.*;
import java.net.*;

public class S75AllHeaders {
	public static void main(String[] args) {
		//for (int i = 0; i < args.length; i++) {
			try {
				// URL u = new URL(args[i]);
				URL u = new URL("https://www.hanbat.ac.kr");
				URLConnection uc = u.openConnection();
				for (int j = 0;; j++) { // j=1 -> j=0
					String header = uc.getHeaderField(j);
					if (header == null)
						break;
					System.out.println(uc.getHeaderFieldKey(j) + ": " + header);
				}
			} catch (MalformedURLException ex) {
				System.err.println(" is not a URL I understand.");
			} catch (IOException ex) {
				System.err.println(ex);
			}
			System.out.println();
		}
	}
