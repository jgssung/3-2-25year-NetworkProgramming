package InternetAddress;

import java.io.IOException;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class jsouphanbat {
    public static void main(String[] args) {

        String url = "https://www.hanbat.ac.kr";
        int maxRetries = 3;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                System.out.println("🔄 접속 시도 " + attempt + "/" + maxRetries + "...");
                
                Document doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                        .timeout(60000)
                        .followRedirects(true)
                        .get();

                System.out.println("✅ 접속 성공!\n");
                
                // <title> 출력
                System.out.println("Page Title: " + doc.title());
                System.out.println();

                // 모든 <a> 태그의 텍스트와 href 속성 출력
                Elements links = doc.select("a[href]");
                System.out.println("📌 총 링크 개수: " + links.size() + "\n");

                for (Element link : links) {
                    String text = link.text();
                    String href = link.attr("href");
                    
                    // 빈 링크는 출력 안 함
                    if (!text.trim().isEmpty() || !href.trim().isEmpty()) {
                        System.out.println("Text: " + text);
                        System.out.println("Href: " + href);
                        System.out.println("------------------------------");
                    }
                }
                
                break;  // 성공하면 종료

            } catch (IOException e) {
                System.out.println("❌ 접속 실패: " + e.getMessage());
                
                if (attempt == maxRetries) {
                    System.out.println("\n⚠️ 최대 재시도 횟수 초과");
                    e.printStackTrace();
                } else {
                    System.out.println("⏳ 3초 후 재시도...\n");
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException ie) {
                        ie.printStackTrace();
                    }
                }
            }
        }
    }
}
