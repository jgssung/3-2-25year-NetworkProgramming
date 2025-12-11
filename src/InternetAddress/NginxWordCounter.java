package InternetAddress;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class NginxWordCounter {

    public static void main(String[] args) {
        String url = "http://localhost:8888"; 
        // 찾으려는 단어
        String targetWord = "you"; 

        try {
            Document doc = Jsoup.connect(url)
                                .timeout(5000)
                                .get();
            
            System.out.println("Page Title: " + doc.title());
            System.out.println("-----------------------------------------");

            // 페이지의 모든 텍스트 콘텐츠를 추출합니다.
            String fullText = doc.text();

            // 정규 표현식을 사용하여 'you' 단어의 개수를 셉니다.
            // \b : 단어 경계(Word Boundary)를 나타내어 정확히 'you'만 카운트
            // Pattern.CASE_INSENSITIVE : 대소문자 구분 없이 매칭
            Pattern pattern = Pattern.compile("\\b" + targetWord + "\\b", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(fullText);

            int count = 0;
            while (matcher.find()) {
                count++;
            }

            // 결과 출력
            System.out.println("🔍 분석 URL: " + url);
            System.out.println("✅ 단어 '" + targetWord + "'의 총 개수: " + count + "개");
            System.out.println("-----------------------------------------");
            
        } catch (IOException e) {
            System.err.println("❌ 서버 접속 실패: Nginx가 8888 포트로 실행 중인지 확인하세요.");
            e.printStackTrace();
        }
    }
}