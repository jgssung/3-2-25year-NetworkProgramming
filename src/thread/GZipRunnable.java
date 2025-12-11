package thread;

import java.io.*;
import java.util.zip.*;

public class GZipRunnable implements Runnable { // file receive. input file, file size down
	private final File input;

	public GZipRunnable(File input) {
		this.input = input;
	}

	@Override
	public void run() {
// don't compress an already compressed file
		if (!input.getName().endsWith(".gz")) {	// *.gz means already file size down(zip)
			File output = new File(input.getParent(), input.getName() + ".gz");
			if (!output.exists()) { // Don't overwrite an existing file
				try ( // with resources; requires Java 7
						InputStream in = new BufferedInputStream(new FileInputStream(input));
						OutputStream out = new BufferedOutputStream(
								new GZIPOutputStream(new FileOutputStream(output)));) {	//GZIPOutputStream write. 1 byte read -> 1 byte write. Just outputstream means copy buy use GZIP. it means zip.
					int b;
					while ((b = in.read()) != -1)
						out.write(b);
					out.flush();
				} catch (IOException ex) {
					System.err.println(ex);
				}
			}
		}
	}
}