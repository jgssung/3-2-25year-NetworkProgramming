package InternetAddress;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


public class HttpClient {

	public static void main(String[] args) {

		// TODO Auto-generated method stub

		String url = "https://www.hanbat.ac.kr";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()

                .uri(URI.create(url))

                .GET()

                .build();

        try {

            HttpResponse<String> response = client.send(

                    request,

                    HttpResponse.BodyHandlers.ofString()

            );

            // HTTP 상태 코드 확인

            System.out.println("Status: " + response.statusCode());

            System.out.println("===== BODY START =====");

            System.out.println(response.body());

            System.out.println("===== BODY END =====");

        } catch (IOException | InterruptedException e) {

        	 e.printStackTrace();

        }

	}

}