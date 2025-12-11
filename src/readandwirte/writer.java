package readandwirte;

import java.nio.charset.StandardCharsets;
import java.io.*;
public class writer {
public static void main(String[] args) {

		

		try (OutputStream outFile = new FileOutputStream("data.txt");

				OutputStreamWriter outWriter = new OutputStreamWriter(outFile, "UTF-8") ) {

			

			 outWriter.write("한밭대학교test1234");  
		 

		} catch (IOException ex) {

			System.err.println(ex.getMessage());

		}

		 File file = new File("data.txt");
	        if (file.exists()) {
	            long fileSize = file.length();
	            System.out.println("파일 크기 = " + fileSize + " bytes");
	        } else {
	            System.out.println("파일이 존재하지 않음");
	        }

		try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(System.out,"utf-8"))) {

			out.write("한밭대학교test1234");
			

 			

		} catch (IOException ex) {

			System.err.println(ex.getMessage());

		}

	}
}
