/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package advanced_task_6;

import java.io.IOException;
import java.util.Scanner;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class Advanced_Task_6 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        Document doc = null;
        String currURL = null;
        
        while(true){
            if(doc == null){
                String URL = prompt(sc, "Enter a URL (e.g. wikipedia.org) OR type 'q' to Quit: ");
                if(URL.equalsIgnoreCase("q"))
                    break;
                
                if(!URL.matches("(?i)^https?://.*"))
                    URL = "https://" + URL;
                
                try{
                    doc = Jsoup.connect(URL).userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                            .timeout(10000)
                            .get();
                    
                    currURL = URL;
                    System.out.println();
                    System.out.println("Fetched: " + currURL);
                    System.out.println("Page Title: " + doc.title());
                }catch(IOException e){
                    System.out.println("Failed to fetch the page. Details: " + e.getMessage());
                    doc = null;
                    continue;
                }
            }
            
            System.out.println();
            System.out.println("Choose an option: ");
            System.out.println("1. Show page title");
            System.out.println("2. List headings (h1-h3)");;
            System.out.println("3. List links");
            System.out.println("4. Preview paragraphs");
            System.out.println("5. Custom CSS Selector");
            System.out.println("6. Fetch a different URL");
            System.out.println("0: Exit");
            
            System.out.print("Enter your choice: ");
            String choice = prompt(sc, "Your choice: ");
            switch(choice){
                case "1":
                    System.out.println("Title: " + doc.title());
                    break;
                    
                case "2":
                    listHeadings(doc);
                    break;
                    
                case "3":
                    listLinks(doc, sc);
                    break;
                    
                case "4":
                    listParagraphs(doc, sc);
                    break;
                
                case "5":
                    runCustomSelector(doc, sc);
                    break;
                    
                case "6":
                    doc = null;
                    currURL = null;
                    break;
                    
                case "0":
                    System.exit(0);
                    
                default :
                    System.out.println("Invalid Choice....Try Again!!!");
            }
        }
        
        System.out.println();
        System.out.println("See you later!!");
    }
    
    public static String prompt(Scanner sc, String message){
        System.out.print(message);
        return sc.nextLine().trim();
    }
    
    public static int promptInt(Scanner sc, String message, int defaultValue){
        String input = prompt(sc, message);
        if(input.isEmpty()){
            return defaultValue;
        }
        
        try{
            return Integer.parseInt(input);
        }catch(NumberFormatException e){
            return defaultValue;
        }
    }
    
    public static void listHeadings(Document doc){
        Elements headings = doc.select("h1, h2, h3");
        
        if(headings.isEmpty()){
            System.out.println("No headings found!!!");
            return;
        }
        
        int index = 1;
        for(Element h : headings){
            System.out.println(index + ". " + h.tagName().toUpperCase() + ": " + h.text());
            index++;
        }
    }
    
    public static void listLinks(Document doc, Scanner sc){
        Elements links = doc.select("a[href]");
        if(links.isEmpty()){
            System.out.println("No links found.");
            return ;
        }
        
        int limit = promptInt(sc, "How many links to show? (default 10): ", 10);
        System.out.println("Showing up to " + limit + " links:");
        
        int shown = 0;
        for(Element link : links){
            String text = link.text().trim();
            String href = link.absUrl("href");
            
            if(href.isEmpty()){
                href = link.attr("href");
            }
            
            if(text.isEmpty())
                text = ("no link text");
            
            System.out.println((shown + 1) + ". " + text + " ->> " + href) ;
            shown++;
            if(shown >= limit)
                break;
        }
        System.out.println("Total links found: "+ links.size());
    }
    
    public static void listParagraphs(Document doc, Scanner sc){
        Elements paragraphs = doc.select("p");
        if(paragraphs.isEmpty()){
            System.out.println("No paragraph found!!!");
            return;
        }
        
        int limit = promptInt(sc, "How many paragraph to preview? (default 5): ", 5);
        System.out.println("Showing up to " + limit + " paragraphs: ");
        
        int shown = 0;
        for(Element p : paragraphs){
            String preview = shrink(p.text(), 140);
            if(!preview.isEmpty()){
                System.out.println((shown + 1) + ". " + preview);
                shown++;
            }
            
            if(shown >= limit)
                break;
        }
        
        System.out.println("Total paragraphs found: " + paragraphs.size());
    }
    
    public static void runCustomSelector(Document doc, Scanner sc){
        String selector = prompt(sc, "Enter a CSS selector (example: div.article h2): ");
        if(selector.isEmpty()){
            System.out.println("Selector cannot be empty");
            return;
        }
        
        String attributes = prompt(sc, "Optional attributes to extract (blank for text): ");
        int limit = promptInt(sc, "How many results to show? (default 10): ", 10);
        
        Elements elements = doc.select(selector);
        if(elements.isEmpty()){
            System.out.println("No elements matched your selector");
            return;
        }
        
        System.out.println("Showing up to " + limit + " results: ");
        int shown = 0;
        for(Element e : elements){
            String output;
            if(attributes.isEmpty()){
                output = e.text();
            }else if(attributes.equalsIgnoreCase("href")){
                output = e.absUrl("href");
                
                if(output.isEmpty()){
                    output = e.attr("href");
                }
            }else{
                output = e.attr(attributes);
            }
            
            if(output == null || output.trim().isEmpty()){
                output = "(empty)";
            }
            
            System.out.println((shown + 1) + ". " + shrink(output.trim(), 160));
            shown++;
            
            if(shown >= limit)
                break;
        }
        System.out.println("Total matches found: " + elements.size());
    }
    
    public static String shrink(String text, int maxLen){
        if (text == null){
            return "";
        }
        
        String cleaned = text.trim().replaceAll("\\s+", " ");
        if(cleaned.length() <= maxLen){
            return cleaned;
        }
        
        return cleaned.substring(0, Math.max(0, maxLen - 3)) + "...";
    }
}
