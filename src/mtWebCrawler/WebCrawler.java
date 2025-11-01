package mtWebCrawler;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class WebCrawler implements Runnable {
	private static final int MAX_DEPTH = 2;
	private int botID;
	private Thread thread;
	private Queue<String> URLs = new PriorityQueue<>();
	private static Map<String, Boolean> visitedURLs = new ConcurrentHashMap<>();
	private static Map<String, Boolean> visitedContent = new ConcurrentHashMap<>();

	public WebCrawler(int botID, String startURL) {
		this.botID = botID;
		this.URLs.add(startURL);
		thread = new Thread(this);
		thread.start();
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
		crawl();
	}

	public void crawl() {
		int qLevel = 0;
		while (qLevel < MAX_DEPTH && !URLs.isEmpty()) {
			int size = URLs.size();
			for (int i = 0; i < size; i++) {
				String currentURL = URLs.poll();
				processHTMLContent(currentURL);
			}
			qLevel++;
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public String getHashedHtmlContent(String htmlContent) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hashedHtmlContentBytes = md.digest(htmlContent.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : hashedHtmlContentBytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			return "";
		}
	}

	public void processHTMLContent(String URL) {
		try {
			Connection con = Jsoup.connect(URL);
			Document document = con.get();
			if (con.response().statusCode() == 200) {
				System.out.println("Spider Bot: [" + botID + "]: " + "Received webpage at [" + URL + "].");
				String htmlContent = document.html();
				String hashedHtmlContent = getHashedHtmlContent(htmlContent);
				if (hashedHtmlContent.length() > 0 && !visitedContent.containsKey(hashedHtmlContent)) {
					visitedContent.put(hashedHtmlContent.toString(), true);
					for (Element link : document.select("a[href]")) {
						String nextURL = link.absUrl("href");
						if (!visitedURLs.containsKey(nextURL)) {
							visitedURLs.put(nextURL, true);
							System.out.println("New URL added: [" + nextURL + "].");
							URLs.add(nextURL);
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
