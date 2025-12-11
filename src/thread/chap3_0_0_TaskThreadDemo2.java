package thread;

	public class chap3_0_0_TaskThreadDemo2 {

		public static void main(String[] args) {

	 

			Thread printA = new PrintChar('a', 100);

			Thread printB = new PrintChar('b', 100);

			

			Runnable print100 = new PrintNumJoin(100);

			//PrintNum print100 = new PrintNum(100);

			Thread thread3 = new Thread(print100);  //스레드를 만든다. runnable 인자를 집어넣음

			thread3.start();

		//	thread3.run(); 1부터 100까지 프린팅되고 이거(run) 끝나야 start

	 		printA.start();

	  		printB.start();
// A - a 100번, B - b 100번, thread3 - 1부터 100까지 100번 왔다갔다 함
		}

	}

	class PrintChar extends Thread {

		private char charToPrint;  

		private int times; 

		public PrintChar(char c, int t) {

			charToPrint = c;

			times = t;

		}

		@Override  

		public void run() {

			for (int i = 0; i < times; i++) {

				System.out.print(charToPrint+" ");

			}

		}

	}

	class PrintNum implements Runnable {

		private int lastNum;

		public PrintNum(int n) {

			lastNum = n;

		}

		public void run() {

			for (int i = 1; i <= lastNum; i++) {

				System.out.print(i+" ");

			}

		}
	}
		class PrintNumJoin implements Runnable {

			private int lastNum;

			public PrintNumJoin(int n) {

				lastNum = n;

			}

			public void run() {

				Thread thread4 = new Thread(new PrintChar('C', 10));

				thread4.start();

				try {

					for (int i = 1; i <= lastNum; i++) {

						System.out.print(" " + i);

						if (i == 3)

							thread4.join();

					}

				} catch (InterruptedException ex) {

				}

			}

		}

