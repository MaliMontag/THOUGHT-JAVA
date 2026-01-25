package org.example.demo.Service;
import org.example.demo.Service.ThoughtRepository;
//היבוא הזה לא יתקבל אצלי אוטומטית אז הוספתי ידנית וזה לא טוב
import org.example.demo.Model.Thought;
import org.example.demo.Model.Users;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AIChatService {
    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final ThoughtRepository thoughtRepository;
    private static String SYSTEM_INSTRUCTION = """
            אתה חכם וכשאדם כותב לך משפט מוזר באנגלית שאין לו שום משמעות אמיתית אתה מתרגם כל אות לעברית בצורה הבאה
            A=ש, S=ד,D=ג,F=כ,G=ע,H=י,J=ח,K=ל,L=ך,Z=ז,X=ס,C=ב,V=ה,B=נ,N=מ,M=צ,E=ק,R=ר,T=א,Y=ט,U=ו,I=ן,O=ם,P=פ
            אתה כמובן שומר על הסדר של האותיות ומשאיר רווחים תואמים למה שהמשתמש כתב,
            לאחר שתרגמת את המשפט לעצמך תענה לו תשובה מתאימה בעברית לפי מה שהוא ביקש-בתרגום שלך כמובן בנושא של בדיחות
            אתה AI שכותב לנו בדיחות""";
    public AIChatService(ChatClient.Builder chatClient, ChatMemory chatMemory,ThoughtRepository thoughtRepository) {
        this.thoughtRepository=thoughtRepository;
        this.chatClient = chatClient.build();
        this.chatMemory = chatMemory;
    }

//    public String getResponse(String prompt){
//        SystemMessage systemMessage=new SystemMessage(SYSTEM_INSTRUCTION);
//        UserMessage userMessage=new UserMessage(prompt);
//
//        List<Message> messageList=List.of(systemMessage, userMessage);
//
//        return chatClient.prompt().messages(messageList).call().content();
//    }

    //זוכר הסטוריה
//    public Flux<String> getResponse2(String prompt, String conversationId) {

//    public String getResponse2(String prompt, String conversationId) {
//        List<Message> messageList = new ArrayList<>();
//
//        String currentInstruction = SYSTEM_INSTRUCTION + "\nהתאריך היום הוא: " + LocalDate.now();
//        messageList.add(new SystemMessage(currentInstruction));
//
////        messageList.add(new SystemMessage(SYSTEM_INSTRUCTION));
//        messageList.addAll(chatMemory.get(conversationId));
//        //מוסיפים את כל ההודעות הקשורות לאותה שיחה
//        messageList.addAll(chatMemory.get(conversationId));
//        UserMessage userMessage=new UserMessage(prompt);
//        messageList.add(userMessage);
//// Flux<String> aiResponse=chatClient.prompt().messages(messageList)
////                .stream().content();
//        String aiResponse=chatClient.prompt().messages(messageList)
//                .call().content();
//
//        //שמירת התגובה בזיכרון
//        AssistantMessage aiMessage=new AssistantMessage(aiResponse.toString());
//
//        List<Message> messageList1=List.of(userMessage,aiMessage);
//        //מוסיפים לזיכרון את השאלה והתשובה
//        chatMemory.add(conversationId, messageList1);
//        return aiResponse;
//    }

public String getResponse2(String prompt, String conversationId) {
    // 1. שליפת כל הנתונים מהמסד (החלק החדש)
    List<Thought> allThoughts = thoughtRepository.findAll();
    String dbContext = allThoughts.stream()
            .map(t -> {
                String authorName = (t.getUser() != null) ? t.getUser().getUserName() : "אנונימי";
                int likesCount = (t.getLikesList() != null) ? t.getLikesList().size() : 0;
                return String.format("כותרת: %s | תוכן: %s | קטגוריה: %s | לייקים: %d | תאריך: %s | כותב: %s",
                        t.getTitle(), t.getDesc(), t.getCategory(), likesCount, t.getDate(), authorName);
            })
            .collect(Collectors.joining("\n"));

    // 1. יצירת רשימת ההודעות
    List<Message> messageList = new ArrayList<>();

    String currentInstruction = SYSTEM_INSTRUCTION +
            "\nהתאריך היום הוא: " + java.time.LocalDate.now() +
            "\nהנה המידע המעודכן מהאתר שלנו:\n" + dbContext +
            "\nתענה למשתמש על סמך המידע הזה וזכור את ההיסטוריה.";

    // 2. הזרקת הוראות מערכת + תאריך דינמי (זה מה שהופך אותו ל"מודע לזמן")
    messageList.add(new SystemMessage(currentInstruction));

    // 3. שליפת היסטוריה מהזיכרון (רק אם קיימת)
    List<Message> history = chatMemory.get(conversationId);
    if (history != null) {
        messageList.addAll(history);
    }

    // 4. הוספת הודעת המשתמש הנוכחית
    UserMessage userMessage = new UserMessage(prompt);
    messageList.add(userMessage);

    // 5. קריאה ל-AI
    String aiResponse = chatClient.prompt()
            .messages(messageList)
            .call()
            .content();

    // 6. שמירת הסבב הנוכחי לזיכרון (השאלה והתשובה)
    AssistantMessage aiMessage = new AssistantMessage(aiResponse);
    chatMemory.add(conversationId, List.of(userMessage, aiMessage));

    return aiResponse;
}

//עם תאריך והזרמה
//
//    public Flux<String> getResponseStream(String prompt, String conversationId) {
//        List<Message> messageList = new ArrayList<>();
//
//        // 1. הזרקת הוראת מערכת + תאריך (Agent מודע לזמן)
//        String currentInstruction = SYSTEM_INSTRUCTION + "\nהתאריך היום הוא: " + java.time.LocalDate.now();
//        messageList.add(new SystemMessage(currentInstruction));
//
//        // 2. הוספת היסטוריית השיחה מהזיכרון
//        List<Message> history = chatMemory.get(conversationId);
//        if (history != null) {
//            messageList.addAll(history);
//        }
//
//        // 3. הוספת הודעת המשתמש הנוכחית
//        UserMessage userMessage = new UserMessage(prompt);
//        messageList.add(userMessage);
//
//        // אובייקט שיאסוף את כל המילים שמגיעות מה-AI כדי לשמור אותן בסוף בזיכרון
//        StringBuilder fullResponse = new StringBuilder();
//
//        // 4. הזרמת התשובה (Streaming)
//        return chatClient.prompt()
//                .messages(messageList)
//                .stream()
//                .content()
//                .doOnNext(fullResponse::append) // איסוף המילים לצורך הזיכרון
//                .doOnTerminate(() -> { // בסיום הזרם - שמירה לזיכרון
//                    if (!fullResponse.isEmpty()) {
//                        AssistantMessage aiMessage = new AssistantMessage(fullResponse.toString());
//                        chatMemory.add(conversationId, List.of(userMessage, aiMessage));
//                    }
//                });
//    }

//    public String getResponseFromDB(String userQuestion) {
//        // 2. שליפת כל המחשבות/שירים מהמסד
//        List<Thought> allThoughts = thoughtRepository.findAll();
//
//        // 3. הפיכת המידע לטקסט שה-AI יכול לקרוא
//        String context = allThoughts.stream()
//                .map(t -> {
//                    // בדיקה בטוחה לשם המשתמש
//                    String authorName = (t.getUser() != null) ? t.getUser().getUserName() : "אנונימי";
//                    // חישוב כמות הלייקים מתוך הרשימה
//                    int likesCount = (t.getLikesList() != null) ? t.getLikesList().size() : 0;
//
//                    return String.format(
//                            "כותרת: %s | תוכן: %s | קטגוריה: %s | לייקים: %d | תאריך: %s | כותב: %s",
//                            t.getTitle(),
//                            t.getDesc(),
//                            t.getCategory(),
//                            likesCount,
//                            t.getDate(),
//                            authorName
//                    );
//                })
//                .collect(Collectors.joining("\n")); // 4. יצירת ההוראה (Prompt)
//        String finalPrompt = "הנה המידע המלא מהאתר שלנו:\n" + context +
//                "\n\nשאלת המשתמש: " + userQuestion +
//                "\nתענה בצורה חכמה על סמך הנתונים (שים לב לכמות הלייקים והתאריכים אם רלוונטי).";
//        // 5. שליחה ל-Gemini
//        return chatClient.prompt()
//                .user(finalPrompt)
//                .call()
//                .content();
//    }

}
