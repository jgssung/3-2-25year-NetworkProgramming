package readandwirte;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class reader {
	public static void main(String[] args) {

		 //FileReader in = new FileReader("dataWriter.txt"  , Charset.forName("utf-8"))  // java 11 

				

				try (FileReader in = new FileReader("dataWriter1017.txt", StandardCharsets.UTF_8 );  

						FileWriter out = new FileWriter("dataout1017.txt" )

				) {

					int c;

					while ((c = in.read()) != -1) {

						out.write(c);

						System.out.println((char) c);

					}

					// out.write("test");

					System.out.println(in.getEncoding()); // current encoding

					System.out.println(out.getEncoding()); // current encoding

				} catch (IOException ex) {

					System.err.println(ex.getMessage());

				}

			}
}
