package InternetAddress;

import java.net.*;

public class OReillyByName {
	public static void main(String[] args) {
		try {
			//InetAddress address = InetAddress.getByName("www.google.com");
			InetAddress address = InetAddress.getByName("www.hanbat.ac.kr");
			// InetAddress address = InetAddress.getByName("www.oreilly.com"); // getByName이라는게 DNS에 물어보고옴
			System.out.println(address);
			System.out.println("Host Name: "+address.getHostName());
			System.out.println("Canonical Host Name: " + address.getCanonicalHostName());	
			
			InetAddress address2 = InetAddress.getByName("223.194.192.38");
			System.out.println("Host Name: "+address2.getHostName());

			//System.out.println(InetAddress.getByName("123.1.1.300").getHostName()); //exception wrong num
			//System.out.println(InetAddress.getByName("www.ac.ac.ac")); // error
			System.out.println(InetAddress.getByName("123.123.123.123"));
			//String addresses = InetAddress.getByName("1.3.3.4").getHostName();
			//System.out.println(addresses);
			InetAddress[] addresses = InetAddress.getAllByName("www.naver.com");
			for (InetAddress address3 : addresses) {
				System.out.println(address3);
			}
			
			
			InetAddress address5 = InetAddress.getLocalHost();
			System.out.println(address5);
			
			InetAddress ia = InetAddress.getByName("208.201.239.100");
			System.out.println(ia.getCanonicalHostName());
			
			
			InetAddress me = InetAddress.getLocalHost();

			String dottedQuad = me.getHostAddress();
			System.out.println("My address is " + dottedQuad);
			
			
		} catch (UnknownHostException ex) {
			System.out.println("Could not find");
		}
	}
}