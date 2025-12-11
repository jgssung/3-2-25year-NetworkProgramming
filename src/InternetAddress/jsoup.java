package InternetAddress;

import java.io.IOException;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class jsoup { // 클래스 이름 그대로 유지
	public static void main(String[] args) {

		 // 내 컴퓨터에 설치된 Nginx 서버 주소
		 String url = "http://localhost:8888";

	        try {
	            System.out.println("내 컴퓨터 웹 서버(" + url + ")에 접속 시도 중...");

	            // 1. 로컬 서버 접속 (외부망을 안 타서 아주 빠름)
	            Document doc = Jsoup.connect(url).get();

	            System.out.println("✅ 접속 성공! HTML 문서를 가져왔습니다.");
	            System.out.println("페이지 제목: " + doc.title());
	            System.out.println("========================================");

	            // 2. 하이퍼링크(a 태그)만 모두 찾아내기
	            Elements links = doc.select("a[href]");

	            if (links.isEmpty()) {
	            	System.out.println("⚠️ 페이지에 링크가 하나도 없습니다.");
	            } else {
	            	// 3. 찾은 링크들을 하나씩 출력
		            for (Element link : links) {
		                System.out.println("텍스트: " + link.text());
		                // attr("href")는 HTML에 적힌 그대로, absUrl("href")는 http:// 포함한 전체 주소
		                System.out.println("링크주소: " + link.attr("href")); 
		                System.out.println("----------------------------------------");
		            }
		            System.out.println("총 " + links.size() + "개의 링크를 찾았습니다.");
	            }

	        } catch (IOException e) {
	        	// Nginx가 안 켜져 있으면 이 에러가 납니다.
	            System.err.println("❌ 접속 실패!");
	            System.err.println("원인: Nginx 서버가 켜져 있지 않거나 포트가 8888이 아닙니다.");
	            System.err.println("해결: 명령 프롬프트(cmd)에서 'start nginx'를 입력했는지 확인하세요.");
	        }
	}
}