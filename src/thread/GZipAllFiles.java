package thread;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class GZipAllFiles {

	  

	  public final static int THREAD_COUNT = 4;

	  public static void main(String[] args) throws InterruptedException {

		long startTime = System.nanoTime(); 

		

		

	    ExecutorService pool = Executors.newFixedThreadPool(THREAD_COUNT); // factory have 4.

		String[] temp = {"data.bin", "data.txt"};

	    for (String filename : temp) {

	      File f = new File(filename);

	      if (f.exists()) {

	        if (f.isDirectory()) {	//	Directory means folder

	          File[] files = f.listFiles();	// inner file list. one more dir, don't do anything. just zip for file .

	          for (int i = 0; i < files.length; i++) {

	            if (!files[i].isDirectory()) { // don't recurse directories

	              Runnable task = new GZipRunnable(files[i]);

	              pool.submit(task);	

	            }

	          }

	        } else {

	          Runnable task = new GZipRunnable(f); // how to time check,

	          pool.submit(task);

	        }

	      }

	    } 

	    pool.shutdown();	// is over? is the end? -> shutdown 해도 끝까지 해줌. (공장문 닫아도 기계는 끝까지 돌아감)

	    pool.awaitTermination(100,TimeUnit.SECONDS);	// pool이 돌아올 때 까지 기다린다. 100초 기다리기. 

	    long elapstedTime =  System.nanoTime()- startTime;  

	    System.out.println("elapsed time="+elapstedTime);   

	  }

	}